package co.com.franchise.integration;

import co.com.franchise.api.dto.BranchResponse;
import co.com.franchise.api.dto.FranchiseResponse;
import co.com.franchise.api.dto.ProductResponse;
import co.com.franchise.api.dto.TopStockProductResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FranchiseApiIntegrationTest {

    @Container
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7");

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", () -> MONGO.getReplicaSetUrl("franchise"));
    }

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void shouldReturnTopStockProductOfEachBranchAfterStockChanges() {
        String franchiseId = createFranchise("Nequi Coffee").id();
        String northId = addBranch(franchiseId, "North Mall").id();
        String southId = addBranch(franchiseId, "South Plaza").id();

        String latteId = addProduct(northId, "Latte", 25).id();
        addProduct(northId, "Espresso", 60);
        addProduct(southId, "Mocha", 8);

        assertThat(getTopStockProducts(franchiseId))
                .extracting(TopStockProductResponse::productName)
                .containsExactlyInAnyOrder("Espresso", "Mocha");

        webTestClient.patch().uri("/api/products/{productId}/stock", latteId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("stock", 100))
                .exchange()
                .expectStatus().isOk();

        assertThat(getTopStockProducts(franchiseId))
                .extracting(TopStockProductResponse::productName)
                .containsExactlyInAnyOrder("Latte", "Mocha");
    }

    @Test
    void shouldRemoveProductOnlyFromItsOwnBranch() {
        String franchiseId = createFranchise("Nequi Bakery").id();
        String northId = addBranch(franchiseId, "North").id();
        String southId = addBranch(franchiseId, "South").id();
        String breadId = addProduct(northId, "Bread", 10).id();

        webTestClient.delete().uri("/api/branches/{branchId}/products/{productId}", southId, breadId)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("PRD-001");

        webTestClient.delete().uri("/api/branches/{branchId}/products/{productId}", northId, breadId)
                .exchange()
                .expectStatus().isNoContent();

        assertThat(getTopStockProducts(franchiseId)).isEmpty();
    }

    @Test
    void shouldRenameFranchiseBranchAndProduct() {
        String franchiseId = createFranchise("Old Franchise").id();
        String branchId = addBranch(franchiseId, "Old Branch").id();
        String productId = addProduct(branchId, "Old Product", 5).id();

        rename("/api/franchises/{id}/name", franchiseId, "New Franchise");
        rename("/api/branches/{id}/name", branchId, "New Branch");
        rename("/api/products/{id}/name", productId, "New Product");

        assertThat(getTopStockProducts(franchiseId))
                .singleElement()
                .satisfies(top -> {
                    assertThat(top.branchName()).isEqualTo("New Branch");
                    assertThat(top.productName()).isEqualTo("New Product");
                });
    }

    @Test
    void shouldRejectInvalidInputWithoutPersistingIt() {
        webTestClient.post().uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "   "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("VAL-001");

        webTestClient.get().uri("/api/franchises/{franchiseId}/top-stock-products", "unknown-id")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRN-001");
    }

    private FranchiseResponse createFranchise(String name) {
        return webTestClient.post().uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", name))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(FranchiseResponse.class)
                .returnResult()
                .getResponseBody();
    }

    private BranchResponse addBranch(String franchiseId, String name) {
        return webTestClient.post().uri("/api/franchises/{franchiseId}/branches", franchiseId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", name))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(BranchResponse.class)
                .returnResult()
                .getResponseBody();
    }

    private ProductResponse addProduct(String branchId, String name, int stock) {
        return webTestClient.post().uri("/api/branches/{branchId}/products", branchId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", name, "stock", stock))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ProductResponse.class)
                .returnResult()
                .getResponseBody();
    }

    private void rename(String uri, String id, String name) {
        webTestClient.patch().uri(uri, id)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", name))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo(name);
    }

    private List<TopStockProductResponse> getTopStockProducts(String franchiseId) {
        return webTestClient.get().uri("/api/franchises/{franchiseId}/top-stock-products", franchiseId)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(TopStockProductResponse.class)
                .returnResult()
                .getResponseBody();
    }
}
