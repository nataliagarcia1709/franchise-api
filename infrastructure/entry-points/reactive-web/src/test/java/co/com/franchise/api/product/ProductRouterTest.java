package co.com.franchise.api.product;

import co.com.franchise.api.error.ErrorHandlingFilter;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.Product;
import co.com.franchise.usecase.product.ProductUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductRouterTest {

    @Mock
    private ProductUseCase productUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        ProductHandler handler = new ProductHandler(productUseCase);
        webTestClient = WebTestClient
                .bindToRouterFunction(new ProductRouter().productRoutes(handler, new ErrorHandlingFilter()))
                .build();
    }

    @Test
    void shouldAddProductToBranch() {
        when(productUseCase.addToBranch("b1", "Latte", 25))
                .thenReturn(Mono.just(Product.builder().id("p1").name("Latte").stock(25).branchId("b1").build()));

        webTestClient.post().uri("/api/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Latte", "stock", 25))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p1")
                .jsonPath("$.stock").isEqualTo(25);
    }

    @Test
    void shouldReturnBadRequestWhenStockIsNegative() {
        when(productUseCase.addToBranch("b1", "Latte", -5))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorMessage.INVALID_STOCK)));

        webTestClient.post().uri("/api/branches/b1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Latte", "stock", -5))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("VAL-002");
    }

    @Test
    void shouldReturnNoContentWhenProductIsRemoved() {
        when(productUseCase.removeFromBranch("b1", "p1")).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/branches/b1/products/p1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void shouldReturnNotFoundWhenProductIsNotInBranch() {
        when(productUseCase.removeFromBranch("b2", "p1"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorMessage.PRODUCT_NOT_FOUND)));

        webTestClient.delete().uri("/api/branches/b2/products/p1")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("PRD-001");
    }

    @Test
    void shouldUpdateProductStock() {
        when(productUseCase.updateStock("p1", 40))
                .thenReturn(Mono.just(Product.builder().id("p1").name("Latte").stock(40).branchId("b1").build()));

        webTestClient.patch().uri("/api/products/p1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("stock", 40))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.stock").isEqualTo(40);
    }

    @Test
    void shouldUpdateProductName() {
        when(productUseCase.updateName("p1", "Iced Latte"))
                .thenReturn(Mono.just(Product.builder().id("p1").name("Iced Latte").stock(40).branchId("b1").build()));

        webTestClient.patch().uri("/api/products/p1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "Iced Latte"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Iced Latte");
    }
}
