package co.com.franchise.mongo.branch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class BranchMongoAdapter implements BranchRepository {

    private final BranchDocumentRepository repository;

    @Override
    public Mono<Branch> save(Branch branch) {
        return repository.save(BranchDocument.fromEntity(branch))
                .map(BranchDocument::toEntity);
    }

    @Override
    public Mono<Branch> findById(String id) {
        return repository.findById(id)
                .map(BranchDocument::toEntity);
    }

    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return repository.findByFranchiseId(franchiseId)
                .map(BranchDocument::toEntity);
    }
}
