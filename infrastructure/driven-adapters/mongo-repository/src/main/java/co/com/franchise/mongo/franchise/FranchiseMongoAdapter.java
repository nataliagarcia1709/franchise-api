package co.com.franchise.mongo.franchise;

import co.com.franchise.model.franchise.Franchise;
import co.com.franchise.model.franchise.gateways.FranchiseRepository;
import co.com.franchise.mongo.resilience.MongoResilience;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class FranchiseMongoAdapter implements FranchiseRepository {

    private final FranchiseDocumentRepository repository;
    private final MongoResilience resilience;

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        return resilience.nonIdempotent(repository.save(FranchiseDocument.fromEntity(franchise)))
                .map(FranchiseDocument::toEntity);
    }

    @Override
    public Mono<Franchise> findById(String id) {
        return resilience.idempotent(repository.findById(id))
                .map(FranchiseDocument::toEntity);
    }
}
