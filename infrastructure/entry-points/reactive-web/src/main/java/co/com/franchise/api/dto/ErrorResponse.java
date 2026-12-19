package co.com.franchise.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ErrorResponse(
        @Schema(example = "FRN-001") String code,
        @Schema(example = "Franchise not found") String message) {
}
