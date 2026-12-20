package co.com.franchise.mongo.branch;

import co.com.franchise.model.branch.Branch;
import co.com.franchise.model.branch.gateways.BranchRepository;
import co.com.franchise.mongo.resilience.MongoResilience;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class BranchMongoAdapter implements BranchRepository {

    private final BranchDocumentRepository repository;
    private final MongoResilience resilience;

    @Override
    public Mono<Branch> save(Branch branch) {
        return resilience.nonIdempotent(repository.save(BranchDocument.fromEntity(branch)))
                .map(BranchDocument::toEntity);
    }

    @Override
    public Mono<Branch> findById(String id) {
        return resilience.idempotent(repository.findById(id))
                .map(BranchDocument::toEntity);
    }

    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return resilience.idempotent(repository.findByFranchiseId(franchiseId))
                .map(BranchDocument::toEntity);
    }
}
