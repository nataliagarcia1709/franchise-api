package co.com.franchise.api.franchise;

import co.com.franchise.api.error.ErrorHandlingFilter;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.exception.TechnicalErrorMessage;
import co.com.franchise.model.exception.TechnicalException;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.product.BranchTopProduct;
import co.com.franchise.model.product.Product;
import co.com.franchise.usecase.franchise.FranchiseUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseRouterTest {

    @Mock
    private FranchiseUseCase franchiseUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        FranchiseHandler handler = new FranchiseHandler(franchiseUseCase);
        webTestClient = WebTestClient
                .bindToRouterFunction(new FranchiseRouter().franchiseRoutes(handler, new ErrorHandlingFilter()))
                .build();
    }

    @Test
    void shouldCreateFranchiseAndReturnCreated() {
        when(franchiseUseCase.create("Nequi Coffee"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Nequi Coffee").build()));

        webTestClient.post().uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Nequi Coffee"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Nequi Coffee");
    }

    @Test
    void shouldReturnBadRequestWhenBodyIsMissing() {
        when(franchiseUseCase.create(isNull()))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorMessage.INVALID_NAME)));

        webTestClient.post().uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("VAL-001");
    }

    @Test
    void shouldReturnBadRequestWhenJsonIsMalformed() {
        webTestClient.post().uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{name:")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("REQ-001");
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownFranchise() {
        when(franchiseUseCase.updateName("missing", "New name"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorMessage.FRANCHISE_NOT_FOUND)));

        webTestClient.patch().uri("/api/franchises/missing/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "New name"))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRN-001")
                .jsonPath("$.message").isEqualTo("Franchise not found");
    }

    @Test
    void shouldReturnTopStockProductOfEachBranch() {
        Product latte = Product.builder().id("p1").name("Latte").stock(40).branchId("b1").build();
        when(franchiseUseCase.getTopStockProductByBranch("f1"))
                .thenReturn(Flux.just(new BranchTopProduct("b1", "North", latte)));

        webTestClient.get().uri("/api/franchises/f1/top-stock-products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].branchName").isEqualTo("North")
                .jsonPath("$[0].productName").isEqualTo("Latte")
                .jsonPath("$[0].stock").isEqualTo(40);
    }

    @Test
    void shouldReturnServiceUnavailableWhenDatabaseIsUnavailable() {
        when(franchiseUseCase.getTopStockProductByBranch("f1"))
                .thenReturn(Flux.error(new TechnicalException(TechnicalErrorMessage.DATABASE_UNAVAILABLE,
                        new IllegalStateException("circuit open"))));

        webTestClient.get().uri("/api/franchises/f1/top-stock-products")
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectBody()
                .jsonPath("$.code").isEqualTo("SYS-002");
    }

    @Test
    void shouldReturnInternalErrorWithoutExposingDetails() {
        when(franchiseUseCase.getTopStockProductByBranch(anyString()))
                .thenReturn(Flux.error(new IllegalStateException("connection refused")));

        webTestClient.get().uri("/api/franchises/f1/top-stock-products")
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.code").isEqualTo("SYS-001")
                .jsonPath("$.message").isEqualTo("Unexpected error");
    }
}
