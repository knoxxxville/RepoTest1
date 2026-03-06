package com.ai.controller;

import com.ai.dto.IssueDebitCardRequest;
import com.ai.dto.IssueDebitCardResponse;
import com.ai.service.DebitCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debit-cards")
@RequiredArgsConstructor
@Tag(name = "Debit Cards", description = "API de emisión y gestión de tarjetas de débito")
public class DebitCardController {

    private final DebitCardService debitCardService;

    @PostMapping(value = "/issue", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Emitir tarjeta de débito",
            description = "Emite una tarjeta de débito para el cliente indicado. Valida: existencia del cliente, ausencia de tarjeta activa y canal válido. Soporta idempotencia mediante requestId."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Tarjeta emitida correctamente",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = IssueDebitCardResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Canal no válido. Valores permitidos: MOBILE_APP, WEB, BRANCH, ATM",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El cliente ya tiene una tarjeta de débito activa",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
    })
    public IssueDebitCardResponse issue(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Solicitud de emisión de tarjeta",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = IssueDebitCardRequest.class),
                            examples = @ExampleObject(
                                    name = "Ejemplo válido",
                                    value = """
                                            {
                                              "customerId": "550e8400-e29b-41d4-a716-446655440000",
                                              "documentNumber": "12345678A",
                                              "channel": "MOBILE_APP",
                                              "requestId": "660e8400-e29b-41d4-a716-446655440001"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody IssueDebitCardRequest request) {
        return debitCardService.issue(request);
    }
}
