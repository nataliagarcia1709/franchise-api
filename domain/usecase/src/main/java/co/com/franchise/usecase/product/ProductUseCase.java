package co.com.franchise.usecase.product;

import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.usecase.validation.NameValidator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ProductUseCase {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Product> addToBranch(String branchId, String name, Integer stock) {
        return Mono.zip(NameValidator.validate(name), validateStock(stock))
                .flatMap(validInput -> branchRepository.findById(branchId)
                        .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.BRANCH_NOT_FOUND)))
                        .map(branch -> Product.builder()
                                .name(validInput.getT1())
                                .stock(validInput.getT2())
                                .branchId(branch.getId())
                                .build()))
                .flatMap(productRepository::save);
    }

    public Mono<Void> removeFromBranch(String branchId, String productId) {
        return productRepository.findById(productId)
                .filter(product -> branchId.equals(product.getBranchId()))
                .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.PRODUCT_NOT_FOUND)))
                .flatMap(product -> productRepository.deleteById(product.getId()));
    }

    public Mono<Product> updateStock(String productId, Integer stock) {
        return validateStock(stock)
                .flatMap(validStock -> findProduct(productId)
                        .map(product -> product.toBuilder().stock(validStock).build()))
                .flatMap(productRepository::save);
    }

    public Mono<Product> updateName(String productId, String name) {
        return NameValidator.validate(name)
                .flatMap(validName -> findProduct(productId)
                        .map(product -> product.toBuilder().name(validName).build()))
                .flatMap(productRepository::save);
    }

    private Mono<Product> findProduct(String productId) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.PRODUCT_NOT_FOUND)));
    }

    private Mono<Integer> validateStock(Integer stock) {
        return Mono.justOrEmpty(stock)
                .filter(value -> value >= 0)
                .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.INVALID_STOCK)));
    }
}
