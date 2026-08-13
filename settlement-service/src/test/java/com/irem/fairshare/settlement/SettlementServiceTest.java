package com.irem.fairshare.settlement;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.irem.fairshare.settlement.dto.CreateSettlementRequest;
import com.irem.fairshare.settlement.dto.SettlementResponse;
import com.irem.fairshare.settlement.exception.ConflictException;
import com.irem.fairshare.settlement.model.OutboxEntry;
import com.irem.fairshare.settlement.model.Settlement;
import com.irem.fairshare.settlement.model.SettlementStatus;
import com.irem.fairshare.settlement.repository.OutboxRepository;
import com.irem.fairshare.settlement.repository.SettlementRepository;
import com.irem.fairshare.settlement.service.SettlementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SettlementServiceTest {

    private static final UUID GROUP = UUID.randomUUID();
    private static final UUID ALI = UUID.randomUUID();
    private static final UUID AYSE = UUID.randomUUID();

    private SettlementRepository settlementRepository;
    private OutboxRepository outboxRepository;
    private SettlementService service;

    @BeforeEach
    void setUp() {
        settlementRepository = mock(SettlementRepository.class);
        outboxRepository = mock(OutboxRepository.class);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        service = new SettlementService(settlementRepository, outboxRepository, mapper, 48);
        when(settlementRepository.saveAndFlush(any(Settlement.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(settlementRepository.save(any(Settlement.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void createPersistsPendingAndEmitsRequestedEvent() {
        when(settlementRepository.existsByGroupIdAndFromUserIdAndToUserIdAndStatus(
                any(), any(), any(), eq(SettlementStatus.PENDING))).thenReturn(false);

        SettlementResponse response = service.create(GROUP,
                new CreateSettlementRequest(ALI, AYSE, new BigDecimal("50.00")));

        assertThat(response.status()).isEqualTo(SettlementStatus.PENDING);
        ArgumentCaptor<OutboxEntry> captor = ArgumentCaptor.forClass(OutboxEntry.class);
        verify(outboxRepository).save(captor.capture());
        assertThat(captor.getValue().getEventType()).isEqualTo("SettlementRequested");
    }

    @Test
    void createRejectsDuplicateActiveSettlement() {
        when(settlementRepository.existsByGroupIdAndFromUserIdAndToUserIdAndStatus(
                any(), any(), any(), eq(SettlementStatus.PENDING))).thenReturn(true);

        assertThatThrownBy(() -> service.create(GROUP,
                new CreateSettlementRequest(ALI, AYSE, new BigDecimal("50.00"))))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void createRejectsSelfSettlement() {
        assertThatThrownBy(() -> service.create(GROUP,
                new CreateSettlementRequest(ALI, ALI, new BigDecimal("50.00"))))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void confirmEmitsConfirmedEvent() {
        Settlement settlement = new Settlement(UUID.randomUUID(), GROUP, ALI, AYSE,
                new BigDecimal("50.00"), java.time.Instant.now().plusSeconds(3600));
        when(settlementRepository.findById(settlement.getId())).thenReturn(Optional.of(settlement));

        SettlementResponse response = service.confirm(settlement.getId(), AYSE);

        assertThat(response.status()).isEqualTo(SettlementStatus.CONFIRMED);
        ArgumentCaptor<OutboxEntry> captor = ArgumentCaptor.forClass(OutboxEntry.class);
        verify(outboxRepository).save(captor.capture());
        assertThat(captor.getValue().getEventType()).isEqualTo("SettlementConfirmed");
        assertThat(captor.getValue().getPayload()).contains(AYSE.toString());
    }
}
