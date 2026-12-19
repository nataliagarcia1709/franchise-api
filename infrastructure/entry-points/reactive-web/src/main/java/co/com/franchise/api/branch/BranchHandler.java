package co.com.franchise.api.branch;

import co.com.franchise.api.dto.BranchResponse;
import co.com.franchise.api.dto.NameRequest;
import co.com.franchise.usecase.branch.BranchUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class BranchHandler {

    private final BranchUseCase branchUseCase;

    public Mono<ServerResponse> addToFranchise(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        return request.bodyToMono(NameRequest.class)
                .defaultIfEmpty(new NameRequest(null))
                .flatMap(body -> branchUseCase.addToFranchise(franchiseId, body.name()))
                .map(BranchResponse::fromEntity)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> updateName(ServerRequest request) {
        String branchId = request.pathVariable("branchId");
        return request.bodyToMono(NameRequest.class)
                .defaultIfEmpty(new NameRequest(null))
                .flatMap(body -> branchUseCase.updateName(branchId, body.name()))
                .map(BranchResponse::fromEntity)
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }
}
