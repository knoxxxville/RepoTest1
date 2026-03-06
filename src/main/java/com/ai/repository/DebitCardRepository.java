package com.ai.repository;

import com.ai.domain.CardStatus;
import com.ai.entity.DebitCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DebitCardRepository extends JpaRepository<DebitCard, UUID> {

    boolean existsByCustomerIdAndStatus(UUID customerId, CardStatus status);

    Optional<DebitCard> findByRequestId(UUID requestId);
}
