package com.ai.service;

import com.ai.domain.CardStatus;
import com.ai.domain.Channel;
import com.ai.dto.IssueDebitCardRequest;
import com.ai.dto.IssueDebitCardResponse;
import com.ai.entity.Customer;
import com.ai.entity.DebitCard;
import com.ai.exception.AlreadyHasActiveDebitCardException;
import com.ai.exception.CustomerNotFoundException;
import com.ai.exception.InvalidChannelException;
import com.ai.repository.CustomerRepository;
import com.ai.repository.DebitCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DebitCardService")
class DebitCardServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private DebitCardRepository debitCardRepository;

    @InjectMocks
    private DebitCardService debitCardService;

    private UUID customerId;
    private UUID requestId;
    private Customer customer;
    private IssueDebitCardRequest validRequest;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        requestId = UUID.randomUUID();
        customer = Customer.builder()
                .id(customerId)
                .documentNumber("12345678A")
                .fullName("John Doe")
                .build();
        validRequest = IssueDebitCardRequest.builder()
                .customerId(customerId)
                .documentNumber("12345678A")
                .channel("MOBILE_APP")
                .requestId(requestId)
                .build();
    }

    @Nested
    @DisplayName("issue - Happy path")
    class IssueSuccess {

        @Test
        @DisplayName("emite tarjeta cuando cliente existe, no tiene activa y canal es válido")
        void shouldIssueCardSuccessfully() {
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
            when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
            when(debitCardRepository.existsByCustomerIdAndStatus(customerId, CardStatus.ACTIVE)).thenReturn(false);
            when(debitCardRepository.save(any(DebitCard.class))).thenAnswer(inv -> inv.getArgument(0));

            IssueDebitCardResponse response = debitCardService.issue(validRequest);

            assertThat(response.getCardId()).isNotNull();
            assertThat(response.getStatus()).isEqualTo(CardStatus.PENDING.name());

            ArgumentCaptor<DebitCard> cardCaptor = ArgumentCaptor.forClass(DebitCard.class);
            verify(debitCardRepository).save(cardCaptor.capture());
            DebitCard savedCard = cardCaptor.getValue();
            assertThat(savedCard.getCustomerId()).isEqualTo(customerId);
            assertThat(savedCard.getStatus()).isEqualTo(CardStatus.PENDING);
            assertThat(savedCard.getRequestId()).isEqualTo(requestId);
            assertThat(savedCard.getChannel()).isEqualTo(Channel.MOBILE_APP);
        }

        @Test
        @DisplayName("acepta todos los canales válidos: WEB, BRANCH, ATM")
        void shouldAcceptAllValidChannels() {
            for (String channelValue : new String[]{"WEB", "BRANCH", "ATM"}) {
                var request = IssueDebitCardRequest.builder()
                        .customerId(customerId)
                        .documentNumber("12345678A")
                        .channel(channelValue)
                        .requestId(UUID.randomUUID())
                        .build();
                when(debitCardRepository.findByRequestId(request.getRequestId())).thenReturn(Optional.empty());
                when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
                when(debitCardRepository.existsByCustomerIdAndStatus(customerId, CardStatus.ACTIVE)).thenReturn(false);
                when(debitCardRepository.save(any(DebitCard.class))).thenAnswer(inv -> inv.getArgument(0));

                IssueDebitCardResponse response = debitCardService.issue(request);

                assertThat(response.getCardId()).isNotNull();
                assertThat(response.getStatus()).isEqualTo(CardStatus.PENDING.name());
            }
        }

        @Test
        @DisplayName("acepta canal en minúsculas (case insensitive)")
        void shouldAcceptChannelCaseInsensitive() {
            var request = IssueDebitCardRequest.builder()
                    .customerId(customerId)
                    .documentNumber("12345678A")
                    .channel("mobile_app")
                    .requestId(requestId)
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
            when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
            when(debitCardRepository.existsByCustomerIdAndStatus(customerId, CardStatus.ACTIVE)).thenReturn(false);
            when(debitCardRepository.save(any(DebitCard.class))).thenAnswer(inv -> inv.getArgument(0));

            IssueDebitCardResponse response = debitCardService.issue(request);

            assertThat(response.getCardId()).isNotNull();
            assertThat(response.getStatus()).isEqualTo(CardStatus.PENDING.name());
        }

        @Test
        @DisplayName("permite emisión cuando cliente tiene tarjeta PENDING pero no ACTIVE")
        void shouldAllowIssueWhenCustomerHasPendingCardButNotActive() {
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
            when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
            when(debitCardRepository.existsByCustomerIdAndStatus(customerId, CardStatus.ACTIVE)).thenReturn(false);
            when(debitCardRepository.save(any(DebitCard.class))).thenAnswer(inv -> inv.getArgument(0));

            IssueDebitCardResponse response = debitCardService.issue(validRequest);

            assertThat(response.getCardId()).isNotNull();
            assertThat(response.getStatus()).isEqualTo(CardStatus.PENDING.name());
        }

        @Test
        @DisplayName("permite emisión cuando cliente tiene tarjeta BLOCKED pero no ACTIVE")
        void shouldAllowIssueWhenCustomerHasBlockedCardButNotActive() {
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
            when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
            when(debitCardRepository.existsByCustomerIdAndStatus(customerId, CardStatus.ACTIVE)).thenReturn(false);
            when(debitCardRepository.save(any(DebitCard.class))).thenAnswer(inv -> inv.getArgument(0));

            IssueDebitCardResponse response = debitCardService.issue(validRequest);

            assertThat(response.getCardId()).isNotNull();
        }
    }

    @Nested
    @DisplayName("issue - Idempotencia")
    class IssueIdempotency {

        @Test
        @DisplayName("devuelve tarjeta existente cuando requestId ya fue procesado")
        void shouldReturnExistingCardWhenRequestIdAlreadyProcessed() {
            UUID existingCardId = UUID.randomUUID();
            DebitCard existingCard = DebitCard.builder()
                    .id(existingCardId)
                    .customerId(customerId)
                    .status(CardStatus.PENDING)
                    .requestId(requestId)
                    .channel(Channel.MOBILE_APP)
                    .createdAt(Instant.now())
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.of(existingCard));

            IssueDebitCardResponse response = debitCardService.issue(validRequest);

            assertThat(response.getCardId()).isEqualTo(existingCardId);
            assertThat(response.getStatus()).isEqualTo(CardStatus.PENDING.name());
            verify(customerRepository, never()).findById(any());
            verify(debitCardRepository, never()).save(any());
        }

        @Test
        @DisplayName("devuelve tarjeta ACTIVE existente en idempotencia")
        void shouldReturnExistingActiveCardOnIdempotentRequest() {
            UUID existingCardId = UUID.randomUUID();
            DebitCard existingCard = DebitCard.builder()
                    .id(existingCardId)
                    .customerId(customerId)
                    .status(CardStatus.ACTIVE)
                    .requestId(requestId)
                    .channel(Channel.WEB)
                    .createdAt(Instant.now())
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.of(existingCard));

            IssueDebitCardResponse response = debitCardService.issue(validRequest);

            assertThat(response.getCardId()).isEqualTo(existingCardId);
            assertThat(response.getStatus()).isEqualTo(CardStatus.ACTIVE.name());
        }
    }

    @Nested
    @DisplayName("issue - Reglas de negocio (excepciones)")
    class IssueBusinessRules {

        @Test
        @DisplayName("lanza InvalidChannelException cuando canal es null")
        void shouldThrowWhenChannelIsNull() {
            var request = IssueDebitCardRequest.builder()
                    .customerId(customerId)
                    .documentNumber("12345678A")
                    .channel(null)
                    .requestId(requestId)
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> debitCardService.issue(request))
                    .isInstanceOf(InvalidChannelException.class)
                    .hasMessageContaining("null");

            verify(customerRepository, never()).findById(any());
            verify(debitCardRepository, never()).save(any());
        }

        @Test
        @DisplayName("lanza InvalidChannelException cuando canal está vacío")
        void shouldThrowWhenChannelIsBlank() {
            var request = IssueDebitCardRequest.builder()
                    .customerId(customerId)
                    .documentNumber("12345678A")
                    .channel("   ")
                    .requestId(requestId)
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> debitCardService.issue(request))
                    .isInstanceOf(InvalidChannelException.class)
                    .hasMessageContaining("   ");

            verify(customerRepository, never()).findById(any());
        }

        @Test
        @DisplayName("lanza InvalidChannelException cuando canal no es válido")
        void shouldThrowWhenChannelIsInvalid() {
            var request = IssueDebitCardRequest.builder()
                    .customerId(customerId)
                    .documentNumber("12345678A")
                    .channel("INVALID_CHANNEL")
                    .requestId(requestId)
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> debitCardService.issue(request))
                    .isInstanceOf(InvalidChannelException.class)
                    .hasMessageContaining("INVALID_CHANNEL");

            verify(customerRepository, never()).findById(any());
        }

        @Test
        @DisplayName("lanza CustomerNotFoundException cuando cliente no existe")
        void shouldThrowWhenCustomerNotFound() {
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
            when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> debitCardService.issue(validRequest))
                    .isInstanceOf(CustomerNotFoundException.class)
                    .hasMessageContaining(customerId.toString());

            verify(debitCardRepository, never()).save(any());
        }

        @Test
        @DisplayName("lanza AlreadyHasActiveDebitCardException cuando cliente tiene tarjeta activa")
        void shouldThrowWhenCustomerHasActiveCard() {
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
            when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
            when(debitCardRepository.existsByCustomerIdAndStatus(customerId, CardStatus.ACTIVE)).thenReturn(true);

            assertThatThrownBy(() -> debitCardService.issue(validRequest))
                    .isInstanceOf(AlreadyHasActiveDebitCardException.class)
                    .hasMessageContaining(customerId.toString());

            verify(debitCardRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("issue - Orden de validación")
    class IssueValidationOrder {

        @Test
        @DisplayName("valida idempotencia antes que canal")
        void shouldCheckIdempotencyBeforeChannel() {
            DebitCard existing = DebitCard.builder()
                    .id(UUID.randomUUID())
                    .customerId(customerId)
                    .status(CardStatus.PENDING)
                    .requestId(requestId)
                    .channel(Channel.MOBILE_APP)
                    .createdAt(Instant.now())
                    .build();
            var requestWithInvalidChannel = IssueDebitCardRequest.builder()
                    .customerId(customerId)
                    .documentNumber("12345678A")
                    .channel("INVALID")
                    .requestId(requestId)
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.of(existing));

            IssueDebitCardResponse response = debitCardService.issue(requestWithInvalidChannel);

            assertThat(response.getCardId()).isEqualTo(existing.getId());
            verify(customerRepository, never()).findById(any());
        }

        @Test
        @DisplayName("valida canal antes que existencia de cliente")
        void shouldCheckChannelBeforeCustomerExistence() {
            var request = IssueDebitCardRequest.builder()
                    .customerId(UUID.randomUUID())
                    .documentNumber("12345678A")
                    .channel("INVALID_CHANNEL")
                    .requestId(requestId)
                    .build();
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> debitCardService.issue(request))
                    .isInstanceOf(InvalidChannelException.class);

            verify(customerRepository, never()).findById(any());
        }

        @Test
        @DisplayName("valida cliente activo después de existencia de cliente")
        void shouldCheckActiveCardAfterCustomerExistence() {
            when(debitCardRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
            when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> debitCardService.issue(validRequest))
                    .isInstanceOf(CustomerNotFoundException.class);

            verify(debitCardRepository, never()).existsByCustomerIdAndStatus(any(), any());
        }
    }
}
