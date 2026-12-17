package co.com.franchise.usecase.branch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.model.exception.BusinessErrorMessage;
import co.com.franchise.model.exception.BusinessException;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.usecase.validation.NameValidator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class BranchUseCase {

    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;

    public Mono<Branch> addToFranchise(String franchiseId, String name) {
        return NameValidator.validate(name)
                .flatMap(validName -> franchiseRepository.findById(franchiseId)
                        .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.FRANCHISE_NOT_FOUND)))
                        .map(franchise -> Branch.builder()
                                .name(validName)
                                .franchiseId(franchise.getId())
                                .build()))
                .flatMap(branchRepository::save);
    }

    public Mono<Branch> updateName(String branchId, String name) {
        return NameValidator.validate(name)
                .flatMap(validName -> branchRepository.findById(branchId)
                        .switchIfEmpty(Mono.error(() -> new BusinessException(BusinessErrorMessage.BRANCH_NOT_FOUND)))
                        .map(branch -> branch.toBuilder().name(validName).build()))
                .flatMap(branchRepository::save);
    }
}
