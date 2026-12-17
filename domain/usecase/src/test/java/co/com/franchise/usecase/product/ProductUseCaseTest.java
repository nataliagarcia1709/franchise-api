package co.com.franchise.usecase.product;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private BranchRepository branchRepository;
    @InjectMocks
    private ProductUseCase productUseCase;

    private final Product latte = Product.builder().id("p1").name("Latte").stock(10).branchId("b1").build();

    @Test
    void shouldAddProductToExistingBranch() {
        when(branchRepository.findById("b1"))
                .thenReturn(Mono.just(Branch.builder().id("b1").name("North").franchiseId("f1").build()));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.addToBranch("b1", "Latte", 10))
                .expectNextMatches(product -> product.getName().equals("Latte")
                        && product.getStock() == 10
                        && product.getBranchId().equals("b1"))
                .verifyComplete();
    }

    @Test
    void shouldFailAddingProductWithNegativeStock() {
        StepVerifier.create(productUseCase.addToBranch("b1", "Latte", -1))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.INVALID_STOCK))
                .verify();

        verify(branchRepository, never()).findById(anyString());
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldFailAddingProductWhenBranchDoesNotExist() {
        when(branchRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.addToBranch("missing", "Latte", 10))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.BRANCH_NOT_FOUND))
                .verify();
    }

    @Test
    void shouldRemoveProductThatBelongsToBranch() {
        when(productRepository.findById("p1")).thenReturn(Mono.just(latte));
        when(productRepository.deleteById("p1")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.removeFromBranch("b1", "p1"))
                .verifyComplete();

        verify(productRepository).deleteById("p1");
    }

    @Test
    void shouldNotRemoveProductFromAnotherBranch() {
        when(productRepository.findById("p1")).thenReturn(Mono.just(latte));

        StepVerifier.create(productUseCase.removeFromBranch("b2", "p1"))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.PRODUCT_NOT_FOUND))
                .verify();

        verify(productRepository, never()).deleteById(anyString());
    }

    @Test
    void shouldUpdateStock() {
        when(productRepository.findById("p1")).thenReturn(Mono.just(latte));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.updateStock("p1", 25))
                .expectNextMatches(product -> product.getStock() == 25 && product.getName().equals("Latte"))
                .verifyComplete();
    }

    @Test
    void shouldFailUpdatingStockWhenStockIsNull() {
        StepVerifier.create(productUseCase.updateStock("p1", null))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.INVALID_STOCK))
                .verify();

        verify(productRepository, never()).findById(anyString());
    }

    @Test
    void shouldUpdateProductName() {
        when(productRepository.findById("p1")).thenReturn(Mono.just(latte));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productUseCase.updateName("p1", "Iced Latte"))
                .expectNextMatches(product -> product.getName().equals("Iced Latte") && product.getStock() == 10)
                .verifyComplete();
    }

    @Test
    void shouldFailUpdatingNameWhenProductDoesNotExist() {
        when(productRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(productUseCase.updateName("missing", "Iced Latte"))
                .expectErrorMatches(error -> hasErrorMessage(error, BusinessErrorMessage.PRODUCT_NOT_FOUND))
                .verify();
    }

    private boolean hasErrorMessage(Throwable error, BusinessErrorMessage expected) {
        return error instanceof BusinessException exception && exception.getErrorMessage() == expected;
    }
}
