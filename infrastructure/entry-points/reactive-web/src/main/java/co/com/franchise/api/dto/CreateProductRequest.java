package co.com.franchise.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateProductRequest(
        @Schema(example = "Latte") String name,
        @Schema(example = "25") Integer stock) {
}
