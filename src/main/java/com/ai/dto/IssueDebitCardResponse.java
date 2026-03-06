package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Respuesta de emisión de tarjeta de débito")
public class IssueDebitCardResponse {

    @Schema(description = "Identificador único de la tarjeta emitida", example = "770e8400-e29b-41d4-a716-446655440002")
    private UUID cardId;

    @Schema(description = "Estado de la tarjeta", example = "PENDING", allowableValues = {"PENDING", "ACTIVE", "BLOCKED", "EXPIRED"})
    private String status;
}
