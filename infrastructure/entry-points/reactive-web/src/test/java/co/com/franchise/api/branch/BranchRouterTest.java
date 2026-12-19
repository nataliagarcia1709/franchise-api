package co.com.franchise.api.branch;

import co.com.franchise.api.error.ErrorHandlingFilter;
import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.usecase.branch.BranchUseCase;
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
class BranchRouterTest {

    @Mock
    private BranchUseCase branchUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        BranchHandler handler = new BranchHandler(branchUseCase);
        webTestClient = WebTestClient
                .bindToRouterFunction(new BranchRouter().branchRoutes(handler, new ErrorHandlingFilter()))
                .build();
    }

    @Test
    void shouldAddBranchToFranchise() {
        when(branchUseCase.addToFranchise("f1", "North"))
                .thenReturn(Mono.just(Branch.builder().id("b1").name("North").franchiseId("f1").build()));

        webTestClient.post().uri("/api/franchises/f1/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "North"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("b1")
                .jsonPath("$.franchiseId").isEqualTo("f1");
    }

    @Test
    void shouldReturnNotFoundWhenFranchiseDoesNotExist() {
        when(branchUseCase.addToFranchise("missing", "North"))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorMessage.FRANCHISE_NOT_FOUND)));

        webTestClient.post().uri("/api/franchises/missing/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "North"))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("FRN-001");
    }

    @Test
    void shouldUpdateBranchName() {
        when(branchUseCase.updateName("b1", "North Mall"))
                .thenReturn(Mono.just(Branch.builder().id("b1").name("North Mall").franchiseId("f1").build()));

        webTestClient.patch().uri("/api/branches/b1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("name", "North Mall"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("North Mall");
    }
}
