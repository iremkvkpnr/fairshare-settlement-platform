package com.irem.fairshare.settlement.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irem.fairshare.events.SettlementExpired;
import com.irem.fairshare.settlement.model.OutboxEntry;
import com.irem.fairshare.settlement.model.Settlement;
import com.irem.fairshare.settlement.model.SettlementStatus;
import com.irem.fairshare.settlement.repository.OutboxRepository;
import com.irem.fairshare.settlement.repository.SettlementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Sweeps PENDING settlements past their expiry window and marks them EXPIRED. */
@Component
public class SettlementExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(SettlementExpiryJob.class);

    private final SettlementRepository settlementRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public SettlementExpiryJob(SettlementRepository settlementRepository,
                               OutboxRepository outboxRepository,
                               ObjectMapper objectMapper) {
        this.settlementRepository = settlementRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${fairshare.settlement.expiry-check-ms:60000}")
    @Transactional
    public void expireStaleSettlements() {
        List<Settlement> stale = settlementRepository
                .findByStatusAndExpiresAtBefore(SettlementStatus.PENDING, Instant.now());
        if (stale.isEmpty()) {
            return;
        }
        for (Settlement s : stale) {
            s.expire();
            settlementRepository.save(s);
            writeOutbox(new SettlementExpired(s.getId(), s.getGroupId(),
                    s.getFromUserId(), s.getToUserId(), Instant.now()));
        }
        log.info("Expired {} stale settlement(s)", stale.size());
    }

    private void writeOutbox(SettlementExpired event) {
        try {
            outboxRepository.save(new OutboxEntry("SettlementExpired",
                    objectMapper.writeValueAsString(event)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("failed to serialize SettlementExpired event", e);
        }
    }
}
