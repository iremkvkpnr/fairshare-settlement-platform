package com.irem.fairshare.expense.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.irem.fairshare.events.SettlementConfirmed;
import com.irem.fairshare.events.Topics;
import com.irem.fairshare.expense.model.ProcessedSettlement;
import com.irem.fairshare.expense.repository.ProcessedSettlementRepository;
import com.irem.fairshare.expense.service.BalanceService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

/**
 * Consumes settlement-events. On {@code SettlementConfirmed} it reduces the corresponding
 * debt. The {@code processed_settlements} table makes the balance update idempotent, so a
 * redelivered event never double-counts.
 */
@Component
public class SettlementEventListener {

    private static final Logger log = LoggerFactory.getLogger(SettlementEventListener.class);

    private final BalanceService balanceService;
    private final ProcessedSettlementRepository processedRepository;
    private final ObjectMapper objectMapper;

    public SettlementEventListener(BalanceService balanceService,
                                   ProcessedSettlementRepository processedRepository,
                                   ObjectMapper objectMapper) {
        this.balanceService = balanceService;
        this.processedRepository = processedRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = Topics.SETTLEMENT_EVENTS, groupId = "expense-balance-updater")
    @Transactional
    public void onSettlementEvent(ConsumerRecord<String, String> record) throws Exception {
        String eventType = headerValue(record, Topics.EVENT_TYPE_HEADER);
        if (!"SettlementConfirmed".equals(eventType)) {
            return; // only confirmations affect balances
        }

        SettlementConfirmed event = objectMapper.readValue(record.value(), SettlementConfirmed.class);
        if (processedRepository.existsById(event.settlementId())) {
            log.info("Settlement {} already applied, skipping", event.settlementId());
            return;
        }

        balanceService.reduceDebt(event.groupId(), event.fromUserId(),
                event.toUserId(), event.amount());
        processedRepository.save(new ProcessedSettlement(event.settlementId()));
        log.info("Applied settlement {}: reduced {}->{} by {}", event.settlementId(),
                event.fromUserId(), event.toUserId(), event.amount());
    }

    private String headerValue(ConsumerRecord<String, String> record, String key) {
        Header header = record.headers().lastHeader(key);
        return header == null ? "unknown" : new String(header.value(), StandardCharsets.UTF_8);
    }
}
