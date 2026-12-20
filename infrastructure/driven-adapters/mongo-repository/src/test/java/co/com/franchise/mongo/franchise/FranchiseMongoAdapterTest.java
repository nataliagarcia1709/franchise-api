package co.com.franchise.mongo.franchise;

import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.mongo.resilience.MongoResilience;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseMongoAdapterTest {

    @Mock
    private FranchiseDocumentRepository repository;
    private FranchiseMongoAdapter adapter;

    @BeforeEach
    void setUp() {
        MongoResilience resilience = new MongoResilience(CircuitBreakerRegistry.ofDefaults(),
                RetryRegistry.ofDefaults(), TimeLimiterRegistry.ofDefaults());
        adapter = new FranchiseMongoAdapter(repository, resilience);
    }

    @Test
    void shouldSaveFranchiseAndReturnItWithGeneratedId() {
        when(repository.save(argThat(document -> document.getId() == null && document.getName().equals("Nequi Coffee"))))
                .thenReturn(Mono.just(new FranchiseDocument("f1", "Nequi Coffee")));

        StepVerifier.create(adapter.save(Franchise.builder().name("Nequi Coffee").build()))
                .expectNextMatches(franchise -> franchise.getId().equals("f1") && franchise.getName().equals("Nequi Coffee"))
                .verifyComplete();
    }

    @Test
    void shouldFindFranchiseById() {
        when(repository.findById("f1")).thenReturn(Mono.just(new FranchiseDocument("f1", "Nequi Coffee")));

        StepVerifier.create(adapter.findById("f1"))
                .expectNextMatches(franchise -> franchise.getName().equals("Nequi Coffee"))
                .verifyComplete();
    }

    @Test
    void shouldCompleteEmptyWhenFranchiseDoesNotExist() {
        when(repository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.findById("missing"))
                .verifyComplete();
    }
}
