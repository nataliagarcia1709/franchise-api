package co.com.franchise.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record StockRequest(
        @Schema(example = "40") Integer stock) {
}
