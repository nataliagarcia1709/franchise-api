package co.com.franchise.mongo.product;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface ProductDocumentRepository extends ReactiveMongoRepository<ProductDocument, String> {

    Mono<ProductDocument> findFirstByBranchIdOrderByStockDesc(String branchId);
}
