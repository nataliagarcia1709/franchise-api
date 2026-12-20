package co.com.franchise.mongo.product;

import co.com.franchise.model.product.Product;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductMongoAdapterTest {

    @Mock
    private ProductDocumentRepository repository;
    private ProductMongoAdapter adapter;

    @BeforeEach
    void setUp() {
        MongoResilience resilience = new MongoResilience(CircuitBreakerRegistry.ofDefaults(),
                RetryRegistry.ofDefaults(), TimeLimiterRegistry.ofDefaults());
        adapter = new ProductMongoAdapter(repository, resilience);
    }

    @Test
    void shouldSaveProductWithAllItsFields() {
        when(repository.save(argThat(document -> document.getStock() == 10 && document.getBranchId().equals("b1"))))
                .thenReturn(Mono.just(new ProductDocument("p1", "Latte", 10, "b1")));

        StepVerifier.create(adapter.save(Product.builder().name("Latte").stock(10).branchId("b1").build()))
                .expectNextMatches(product -> product.getId().equals("p1") && product.getStock() == 10)
                .verifyComplete();
    }

    @Test
    void shouldFindProductById() {
        when(repository.findById("p1")).thenReturn(Mono.just(new ProductDocument("p1", "Latte", 10, "b1")));

        StepVerifier.create(adapter.findById("p1"))
                .expectNextMatches(product -> product.getName().equals("Latte"))
                .verifyComplete();
    }

    @Test
    void shouldDeleteProductById() {
        when(repository.deleteById("p1")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.deleteById("p1"))
                .verifyComplete();

        verify(repository).deleteById("p1");
    }

    @Test
    void shouldReturnProductWithHighestStockOfBranch() {
        when(repository.findFirstByBranchIdOrderByStockDesc("b1"))
                .thenReturn(Mono.just(new ProductDocument("p2", "Espresso", 50, "b1")));

        StepVerifier.create(adapter.findTopStockByBranchId("b1"))
                .expectNextMatches(product -> product.getName().equals("Espresso") && product.getStock() == 50)
                .verifyComplete();
    }

    @Test
    void shouldCompleteEmptyWhenBranchHasNoProducts() {
        when(repository.findFirstByBranchIdOrderByStockDesc("b9")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.findTopStockByBranchId("b9"))
                .verifyComplete();
    }
}
