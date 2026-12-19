package co.com.franchise.api.dto;

import co.com.franchise.model.product.Product;
import io.swagger.v3.oas.annotations.media.Schema;

public record ProductResponse(
        @Schema(example = "6763a1f0c2b5a41e8c3d9a35") String id,
        @Schema(example = "Latte") String name,
        @Schema(example = "25") Integer stock,
        @Schema(example = "6763a1f0c2b5a41e8c3d9a22") String branchId) {

    public static ProductResponse fromEntity(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getStock(), product.getBranchId());
    }
}
