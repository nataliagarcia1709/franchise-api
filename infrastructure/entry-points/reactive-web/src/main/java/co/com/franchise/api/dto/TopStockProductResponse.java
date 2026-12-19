package co.com.franchise.api.dto;

import co.com.franchise.model.product.BranchTopProduct;
import io.swagger.v3.oas.annotations.media.Schema;

public record TopStockProductResponse(
        @Schema(example = "6763a1f0c2b5a41e8c3d9a22") String branchId,
        @Schema(example = "North Mall") String branchName,
        @Schema(example = "6763a1f0c2b5a41e8c3d9a35") String productId,
        @Schema(example = "Latte") String productName,
        @Schema(example = "40") Integer stock) {

    public static TopStockProductResponse fromDomain(BranchTopProduct topProduct) {
        return new TopStockProductResponse(
                topProduct.branchId(),
                topProduct.branchName(),
                topProduct.product().getId(),
                topProduct.product().getName(),
                topProduct.product().getStock());
    }
}
