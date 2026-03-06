package com.ai.service;

import com.ai.domain.CardStatus;
import com.ai.domain.Channel;
import com.ai.dto.IssueDebitCardRequest;
import com.ai.dto.IssueDebitCardResponse;
import com.ai.entity.DebitCard;
import com.ai.exception.AlreadyHasActiveDebitCardException;
import com.ai.exception.CustomerNotFoundException;
import com.ai.exception.InvalidChannelException;
import com.ai.repository.CustomerRepository;
import com.ai.repository.DebitCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DebitCardService {

    private final CustomerRepository customerRepository;
    private final DebitCardRepository debitCardRepository;

    /**
     * Emite una tarjeta de débito aplicando las reglas de negocio:
     * - Cliente debe existir (404 si no)
     * - Cliente no puede tener tarjeta activa (409 si ya tiene)
     * - Canal debe ser válido (400 si no)
     * - Idempotencia por requestId: misma solicitud devuelve la misma tarjeta.
     */
    @Transactional
    public IssueDebitCardResponse issue(IssueDebitCardRequest request) {
        // Idempotencia: si ya se procesó este requestId, devolver la tarjeta existente
        var existing = debitCardRepository.findByRequestId(request.getRequestId());
        if (existing.isPresent()) {
            var card = existing.get();
            return IssueDebitCardResponse.builder()
                    .cardId(card.getId())
                    .status(card.getStatus().name())
                    .build();
        }

        // Rule: channel must be valid
        Channel channel = Channel.from(request.getChannel());
        if (channel == null) {
            throw new InvalidChannelException(request.getChannel());
        }

        // Rule: customer must exist
        var customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.getCustomerId()));

        // Rule: customer must not have active debit card
        if (debitCardRepository.existsByCustomerIdAndStatus(customer.getId(), CardStatus.ACTIVE)) {
            throw new AlreadyHasActiveDebitCardException(customer.getId());
        }

        DebitCard card = DebitCard.builder()
                .id(UUID.randomUUID())
                .customerId(customer.getId())
                .status(CardStatus.PENDING)
                .requestId(request.getRequestId())
                .channel(channel)
                .createdAt(java.time.Instant.now())
                .build();

        debitCardRepository.save(card);

        return IssueDebitCardResponse.builder()
                .cardId(card.getId())
                .status(card.getStatus().name())
                .build();
    }
}
