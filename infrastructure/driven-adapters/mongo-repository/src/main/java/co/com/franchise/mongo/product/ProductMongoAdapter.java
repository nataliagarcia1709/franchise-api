package co.com.franchise.mongo.product;

import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import co.com.franchise.mongo.resilience.MongoResilience;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ProductMongoAdapter implements ProductRepository {

    private final ProductDocumentRepository repository;
    private final MongoResilience resilience;

    @Override
    public Mono<Product> save(Product product) {
        return resilience.nonIdempotent(repository.save(ProductDocument.fromEntity(product)))
                .map(ProductDocument::toEntity);
    }

    @Override
    public Mono<Product> findById(String id) {
        return resilience.idempotent(repository.findById(id))
                .map(ProductDocument::toEntity);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return resilience.idempotent(repository.deleteById(id));
    }

    @Override
    public Mono<Product> findTopStockByBranchId(String branchId) {
        return resilience.idempotent(repository.findFirstByBranchIdOrderByStockDesc(branchId))
                .map(ProductDocument::toEntity);
    }
}
