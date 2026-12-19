package co.com.franchise.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record NameRequest(
        @Schema(example = "Nequi Coffee") String name) {
}
