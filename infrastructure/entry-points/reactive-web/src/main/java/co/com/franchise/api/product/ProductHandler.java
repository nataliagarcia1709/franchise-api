package co.com.franchise.api.product;

import co.com.franchise.api.dto.CreateProductRequest;
import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.api.dto.ProductResponse;
import co.com.franchise.api.dto.StockRequest;
import co.com.franchise.usecase.product.ProductUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductHandler {

    private final ProductUseCase productUseCase;

    public Mono<ServerResponse> addToBranch(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        return request.bodyToMono(CreateProductRequest.class)
                .defaultIfEmpty(new CreateProductRequest(null, null))
                .flatMap(body -> productUseCase.addToBranch(branchId, body.name(), body.stock()))
                .map(ProductResponse::fromEntity)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> removeFromBranch(ServerRequest request) {
        return productUseCase.removeFromBranch(request.pathVariable("branchId"), request.pathVariable("productId"))
                .then(ServerResponse.noContent().build());
    }

    public Mono<ServerResponse> updateStock(ServerRequest request) {
        String productId = request.pathVariable("productId");
        return request.bodyToMono(StockRequest.class)
                .defaultIfEmpty(new StockRequest(null))
                .flatMap(body -> productUseCase.updateStock(productId, body.stock()))
                .map(ProductResponse::fromEntity)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    public Mono<ServerResponse> updateName(ServerRequest request) {
        String productId = request.pathVariable("productId");
        return request.bodyToMono(NameRequest.class)
                .defaultIfEmpty(new NameRequest(null))
                .flatMap(body -> productUseCase.updateName(productId, body.name()))
                .map(ProductResponse::fromEntity)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }
}
