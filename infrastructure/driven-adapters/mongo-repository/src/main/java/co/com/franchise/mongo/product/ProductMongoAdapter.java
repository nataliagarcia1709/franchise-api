package co.com.franchise.mongo.product;

import co.com.franchise.model.product.Product;
import co.com.franchise.model.product.gateways.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ProductMongoAdapter implements ProductRepository {

    private final ProductDocumentRepository repository;

    @Override
    public Mono<Product> save(Product product) {
        return repository.save(ProductDocument.fromEntity(product))
                .map(ProductDocument::toEntity);
    }

    @Override
    public Mono<Product> findById(String id) {
        return repository.findById(id)
                .map(ProductDocument::toEntity);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return repository.deleteById(id);
    }

    @Override
    public Mono<Product> findTopStockByBranchId(String branchId) {
        return repository.findFirstByBranchIdOrderByStockDesc(branchId)
                .map(ProductDocument::toEntity);
    }
}
