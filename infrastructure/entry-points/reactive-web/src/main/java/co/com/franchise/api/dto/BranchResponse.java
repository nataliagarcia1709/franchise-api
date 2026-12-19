package co.com.franchise.api.dto;

import co.com.franchise.model.branch.Branch;
import io.swagger.v3.oas.annotations.media.Schema;

public record BranchResponse(
        @Schema(example = "6763a1f0c2b5a41e8c3d9a22") String id,
        @Schema(example = "North Mall") String name,
        @Schema(example = "6763a1f0c2b5a41e8c3d9a10") String franchiseId) {

    public static BranchResponse fromEntity(Branch branch) {
        return new BranchResponse(branch.getId(), branch.getName(), branch.getFranchiseId());
    }
}
