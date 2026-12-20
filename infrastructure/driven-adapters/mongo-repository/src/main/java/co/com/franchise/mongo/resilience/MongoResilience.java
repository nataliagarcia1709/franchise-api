package co.com.franchise.mongo.resilience;

import co.com.franchise.model.exception.TechnicalErrorMessage;
import co.com.franchise.model.exception.TechnicalException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.reactor.timelimiter.TimeLimiterOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeoutException;

@Component
public class MongoResilience {

    private static final String INSTANCE = "mongo";

    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final TimeLimiter timeLimiter;

    public MongoResilience(CircuitBreakerRegistry circuitBreakerRegistry,
                           RetryRegistry retryRegistry,
                           TimeLimiterRegistry timeLimiterRegistry) {
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker(INSTANCE);
        this.retry = retryRegistry.retry(INSTANCE);
        this.timeLimiter = timeLimiterRegistry.timeLimiter(INSTANCE);
    }

    public <T> Mono<T> idempotent(Mono<T> operation) {
        return operation
                .transformDeferred(TimeLimiterOperator.of(timeLimiter))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry))
                .onErrorMap(this::isUnavailable, this::toTechnicalException);
    }

    public <T> Flux<T> idempotent(Flux<T> operation) {
        return operation
                .transformDeferred(TimeLimiterOperator.of(timeLimiter))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry))
                .onErrorMap(this::isUnavailable, this::toTechnicalException);
    }

    public <T> Mono<T> nonIdempotent(Mono<T> operation) {
        return operation
                .transformDeferred(TimeLimiterOperator.of(timeLimiter))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .onErrorMap(this::isUnavailable, this::toTechnicalException);
    }

    private boolean isUnavailable(Throwable error) {
        return error instanceof CallNotPermittedException || error instanceof TimeoutException;
    }

    private Throwable toTechnicalException(Throwable error) {
        return new TechnicalException(TechnicalErrorMessage.DATABASE_UNAVAILABLE, error);
    }
}
