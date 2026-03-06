package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Solicitud de emisión de tarjeta de débito")
public class IssueDebitCardRequest {

    @NotNull(message = "customerId is required")
    @Schema(description = "Identificador único del cliente", example = "550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID customerId;

    @NotBlank(message = "documentNumber is required")
    @Schema(description = "Número de documento del cliente", example = "12345678A", requiredMode = Schema.RequiredMode.REQUIRED)
    private String documentNumber;

    @NotBlank(message = "channel is required")
    @Schema(description = "Canal de solicitud", example = "MOBILE_APP", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"MOBILE_APP", "WEB", "BRANCH", "ATM"})
    private String channel;

    @NotNull(message = "requestId is required")
    @Schema(description = "Identificador único de la solicitud (idempotencia)", example = "660e8400-e29b-41d4-a716-446655440001", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID requestId;
}
