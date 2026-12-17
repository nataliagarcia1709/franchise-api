package co.com.franchise.usecase.franchise;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;
    @Mock
    private BranchRepository branchRepository;
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private FranchiseUseCase franchiseUseCase;

    @Test
    void shouldCreateFranchiseWithTrimmedName() {
        when(franchiseRepository.save(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(franchiseUseCase.create("  Nequi Coffee "))
                .expectNextMatches(franchise -> franchise.getName().equals("Nequi Coffee"))
                .verifyComplete();
    }

    @Test
    void shouldNotSaveFranchiseWhenNameIsBlank() {
        StepVerifier.create(franchiseUseCase.create(" "))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.INVALID_NAME))
                .verify();

        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void shouldUpdateFranchiseName() {
        Franchise franchise = Franchise.builder().id("f1").name("Old name").build();
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(franchiseUseCase.updateName("f1", "New name"))
                .expectNextMatches(updated -> updated.getId().equals("f1") && updated.getName().equals("New name"))
                .verifyComplete();
    }

    @Test
    void shouldFailUpdatingNameWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(franchiseUseCase.updateName("missing", "New name"))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.FRANCHISE_NOT_FOUND))
                .verify();

        verify(franchiseRepository, never()).save(any());
    }

    @Test
    void shouldReturnTopStockProductForEachBranchWithProducts() {
        Branch north = Branch.builder().id("b1").name("North").franchiseId("f1").build();
        Branch south = Branch.builder().id("b2").name("South").franchiseId("f1").build();
        Product topNorth = Product.builder().id("p1").name("Latte").stock(40).branchId("b1").build();

        when(franchiseRepository.findById("f1"))
                .thenReturn(Mono.just(Franchise.builder().id("f1").name("Nequi Coffee").build()));
        when(branchRepository.findByFranchiseId("f1")).thenReturn(Flux.just(north, south));
        when(productRepository.findTopStockByBranchId("b1")).thenReturn(Mono.just(topNorth));
        when(productRepository.findTopStockByBranchId("b2")).thenReturn(Mono.empty());

        StepVerifier.create(franchiseUseCase.getTopStockProductByBranch("f1"))
                .expectNextMatches(result -> result.branchName().equals("North")
                        && result.product().getStock() == 40)
                .verifyComplete();
    }

    @Test
    void shouldFailGettingTopStockWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(franchiseUseCase.getTopStockProductByBranch("missing"))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.FRANCHISE_NOT_FOUND))
                .verify();
    }

    private boolean hasErrorMessage(Throwable error, BusinessErrorMessage expected) {
        return error instanceof BusinessException exception && exception.getErrorMessage() == expected;
    }
}
