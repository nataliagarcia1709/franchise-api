package co.com.franchise.mongo.franchise;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface FranchiseDocumentRepository extends ReactiveMongoRepository<FranchiseDocument, String> {
}
