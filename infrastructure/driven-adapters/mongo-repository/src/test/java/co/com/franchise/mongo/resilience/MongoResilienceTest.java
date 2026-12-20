package co.com.franchise.mongo.resilience;

import co.com.franchise.model.exception.TechnicalErrorMessage;
import co.com.franchise.model.exception.TechnicalException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MongoResilienceTest {

    private CircuitBreakerRegistry circuitBreakerRegistry;
    private MongoResilience resilience;
    private AtomicInteger attempts;

    @BeforeEach
    void setUp() {
        circuitBreakerRegistry = CircuitBreakerRegistry.of(CircuitBreakerConfig.custom()
                .minimumNumberOfCalls(10)
                .build());
        RetryRegistry retryRegistry = RetryRegistry.of(RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(10))
                .ignoreExceptions(CallNotPermittedException.class)
                .build());
        TimeLimiterRegistry timeLimiterRegistry = TimeLimiterRegistry.of(TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofMillis(100))
                .build());
        resilience = new MongoResilience(circuitBreakerRegistry, retryRegistry, timeLimiterRegistry);
        attempts = new AtomicInteger();
    }

    @Test
    void shouldRetryIdempotentOperationUntilItSucceeds() {
        Mono<String> failsOnce = Mono.defer(() -> attempts.incrementAndGet() == 1
                ? Mono.error(new IllegalStateException("transient failure"))
                : Mono.just("document"));

        StepVerifier.create(resilience.idempotent(failsOnce))
                .expectNext("document")
                .verifyComplete();

        assertEquals(2, attempts.get());
    }

    @Test
    void shouldStopRetryingAfterMaxAttempts() {
        Mono<String> alwaysFails = Mono.defer(() -> {
            attempts.incrementAndGet();
            return Mono.error(new IllegalStateException("database down"));
        });

        StepVerifier.create(resilience.idempotent(alwaysFails))
                .expectError(IllegalStateException.class)
                .verify();

        assertEquals(3, attempts.get());
    }

    @Test
    void shouldRetryIdempotentFlux() {
        Flux<String> failsOnce = Flux.defer(() -> attempts.incrementAndGet() == 1
                ? Flux.error(new IllegalStateException("transient failure"))
                : Flux.just("north", "south"));

        StepVerifier.create(resilience.idempotent(failsOnce))
                .expectNext("north", "south")
                .verifyComplete();
    }

    @Test
    void shouldNotRetryNonIdempotentOperation() {
        Mono<String> alwaysFails = Mono.defer(() -> {
            attempts.incrementAndGet();
            return Mono.error(new IllegalStateException("write failed"));
        });

        StepVerifier.create(resilience.nonIdempotent(alwaysFails))
                .expectError(IllegalStateException.class)
                .verify();

        assertEquals(1, attempts.get());
    }

    @Test
    void shouldFailWithTechnicalExceptionWhenOperationTimesOut() {
        StepVerifier.create(resilience.nonIdempotent(Mono.never()))
                .expectErrorMatches(error -> error instanceof TechnicalException exception
                        && exception.getErrorMessage() == TechnicalErrorMessage.DATABASE_UNAVAILABLE)
                .verify(Duration.ofSeconds(2));
    }

    @Test
    void shouldFailFastWithoutCallingDatabaseWhenCircuitIsOpen() {
        circuitBreakerRegistry.circuitBreaker("mongo").transitionToOpenState();
        Mono<String> operation = Mono.fromCallable(() -> {
            attempts.incrementAndGet();
            return "document";
        });

        StepVerifier.create(resilience.idempotent(operation))
                .expectErrorMatches(error -> error instanceof TechnicalException exception
                        && exception.getCause() instanceof CallNotPermittedException)
                .verify();

        assertEquals(0, attempts.get());
    }
}
