package co.com.franchise.usecase.franchise;

import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.model.product.BranchTopProduct;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.usecase.validation.NameValidator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class FranchiseUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    public Mono<Franchise> create(String name) {
        return NameValidator.validate(name)
                .map(validName -> Franchise.builder().name(validName).build())
                .flatMap(franchiseRepository::save);
    }

    public Mono<Franchise> updateName(String franchiseId, String name) {
        return NameValidator.validate(name)
                .flatMap(validName -> findFranchise(franchiseId)
                        .map(franchise -> franchise.toBuilder().name(validName).build()))
                .flatMap(franchiseRepository::save);
    }

    public Flux<BranchTopProduct> getTopStockProductByBranch(String franchiseId) {
        return findFranchise(franchiseId)
                .flatMapMany(franchise -> branchRepository.findByFranchiseId(franchise.getId()))
                .flatMap(branch -> productRepository.findTopStockByBranchId(branch.getId())
                        .map(product -> new BranchTopProduct(branch.getId(), branch.getName(), product)));
    }

    private Mono<Franchise> findFranchise(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.FRANCHISE_NOT_FOUND)));
    }
}
