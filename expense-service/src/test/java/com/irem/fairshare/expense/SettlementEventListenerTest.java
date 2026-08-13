package com.irem.fairshare.expense;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.irem.fairshare.events.SettlementConfirmed;
import com.irem.fairshare.events.Topics;
import com.irem.fairshare.expense.listener.SettlementEventListener;
import com.irem.fairshare.expense.model.ProcessedSettlement;
import com.irem.fairshare.expense.repository.ProcessedSettlementRepository;
import com.irem.fairshare.expense.service.BalanceService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SettlementEventListenerTest {

    private static final UUID GROUP = UUID.randomUUID();
    private static final UUID ALI = UUID.randomUUID();
    private static final UUID AYSE = UUID.randomUUID();
    private static final UUID SETTLEMENT = UUID.randomUUID();

    private BalanceService balanceService;
    private ProcessedSettlementRepository processedRepository;
    private SettlementEventListener listener;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        balanceService = mock(BalanceService.class);
        processedRepository = mock(ProcessedSettlementRepository.class);
        mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        listener = new SettlementEventListener(balanceService, processedRepository, mapper);
    }

    private ConsumerRecord<String, String> confirmedRecord() throws Exception {
        SettlementConfirmed event = new SettlementConfirmed(SETTLEMENT, GROUP, ALI, AYSE,
                new BigDecimal("50.00"), AYSE, Instant.now());
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                Topics.SETTLEMENT_EVENTS, 0, 0L, null, mapper.writeValueAsString(event));
        record.headers().add(new RecordHeader(Topics.EVENT_TYPE_HEADER,
                "SettlementConfirmed".getBytes(StandardCharsets.UTF_8)));
        return record;
    }

    @Test
    void confirmedEventReducesDebtOnce() throws Exception {
        when(processedRepository.existsById(SETTLEMENT)).thenReturn(false);

        listener.onSettlementEvent(confirmedRecord());

        verify(balanceService).reduceDebt(GROUP, ALI, AYSE, new BigDecimal("50.00"));
        verify(processedRepository).save(any(ProcessedSettlement.class));
    }

    @Test
    void redeliveredEventIsIgnored() throws Exception {
        when(processedRepository.existsById(SETTLEMENT)).thenReturn(true);

        listener.onSettlementEvent(confirmedRecord());

        verify(balanceService, never()).reduceDebt(any(), any(), any(), any());
        verify(processedRepository, never()).save(any());
    }

    @Test
    void nonConfirmedEventIsIgnored() throws Exception {
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                Topics.SETTLEMENT_EVENTS, 0, 0L, null, "{}");
        record.headers().add(new RecordHeader(Topics.EVENT_TYPE_HEADER,
                "SettlementRejected".getBytes(StandardCharsets.UTF_8)));

        listener.onSettlementEvent(record);

        verify(balanceService, never()).reduceDebt(any(), any(), any(), any());
    }
}
