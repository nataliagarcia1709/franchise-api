package co.com.franchise.api.franchise;

import co.com.franchise.api.dto.FranchiseResponse;
import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.api.dto.TopStockProductResponse;
import co.com.franchise.usecase.franchise.FranchiseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class FranchiseHandler {

    private final FranchiseUseCase franchiseUseCase;

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(NameRequest.class)
                .defaultIfEmpty(new NameRequest(null))
                .flatMap(body -> franchiseUseCase.create(body.name()))
                .map(FranchiseResponse::fromEntity)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> updateName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return request.bodyToMono(NameRequest.class)
                .defaultIfEmpty(new NameRequest(null))
                .flatMap(body -> franchiseUseCase.updateName(franchiseId, body.name()))
                .map(FranchiseResponse::fromEntity)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    public Mono<ServerResponse> getTopStockProducts(ServerRequest request) {
        return franchiseUseCase.getTopStockProductByBranch(request.pathVariable("franchiseId"))
                .map(TopStockProductResponse::fromDomain)
                .collectList()
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }
}
