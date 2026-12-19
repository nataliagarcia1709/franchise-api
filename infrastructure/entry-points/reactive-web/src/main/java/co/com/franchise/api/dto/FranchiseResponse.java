package co.com.franchise.api.dto;

import co.com.franchise.model.franchise.Franchise;
import io.swagger.v3.oas.annotations.media.Schema;

public record FranchiseResponse(
        @Schema(example = "6763a1f0c2b5a41e8c3d9a10") String id,
        @Schema(example = "Nequi Coffee") String name) {

    public static FranchiseResponse fromEntity(Franchise franchise) {
        return new FranchiseResponse(franchise.getId(), franchise.getName());
    }
}
