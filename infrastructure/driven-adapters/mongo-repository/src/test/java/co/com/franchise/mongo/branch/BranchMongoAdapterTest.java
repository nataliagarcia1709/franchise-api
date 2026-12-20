package co.com.franchise.mongo.branch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.mongo.resilience.MongoResilience;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchMongoAdapterTest {

    @Mock
    private BranchDocumentRepository repository;
    private BranchMongoAdapter adapter;

    @BeforeEach
    void setUp() {
        MongoResilience resilience = new MongoResilience(CircuitBreakerRegistry.ofDefaults(),
                RetryRegistry.ofDefaults(), TimeLimiterRegistry.ofDefaults());
        adapter = new BranchMongoAdapter(repository, resilience);
    }

    @Test
    void shouldSaveBranchKeepingItsFranchise() {
        when(repository.save(argThat(document -> document.getFranchiseId().equals("f1"))))
                .thenReturn(Mono.just(new BranchDocument("b1", "North", "f1")));

        StepVerifier.create(adapter.save(Branch.builder().name("North").franchiseId("f1").build()))
                .expectNextMatches(branch -> branch.getId().equals("b1") && branch.getFranchiseId().equals("f1"))
                .verifyComplete();
    }

    @Test
    void shouldFindBranchById() {
        when(repository.findById("b1")).thenReturn(Mono.just(new BranchDocument("b1", "North", "f1")));

        StepVerifier.create(adapter.findById("b1"))
                .expectNextMatches(branch -> branch.getName().equals("North"))
                .verifyComplete();
    }

    @Test
    void shouldFindAllBranchesOfFranchise() {
        when(repository.findByFranchiseId("f1")).thenReturn(Flux.just(
                new BranchDocument("b1", "North", "f1"),
                new BranchDocument("b2", "South", "f1")));

        StepVerifier.create(adapter.findByFranchiseId("f1"))
                .expectNextMatches(branch -> branch.getName().equals("North"))
                .expectNextMatches(branch -> branch.getName().equals("South"))
                .verifyComplete();
    }
}
