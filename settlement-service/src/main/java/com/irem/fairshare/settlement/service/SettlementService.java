package com.irem.fairshare.settlement.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irem.fairshare.events.SettlementConfirmed;
import com.irem.fairshare.events.SettlementRejected;
import com.irem.fairshare.events.SettlementRequested;
import com.irem.fairshare.settlement.dto.CreateSettlementRequest;
import com.irem.fairshare.settlement.dto.SettlementResponse;
import com.irem.fairshare.settlement.exception.ConflictException;
import com.irem.fairshare.settlement.exception.NotFoundException;
import com.irem.fairshare.settlement.model.OutboxEntry;
import com.irem.fairshare.settlement.model.Settlement;
import com.irem.fairshare.settlement.model.SettlementStatus;
import com.irem.fairshare.settlement.repository.OutboxRepository;
import com.irem.fairshare.settlement.repository.SettlementRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final long expiryHours;

    public SettlementService(SettlementRepository settlementRepository,
                             OutboxRepository outboxRepository,
                             ObjectMapper objectMapper,
                             @Value("${fairshare.settlement.expiry-hours:48}") long expiryHours) {
        this.settlementRepository = settlementRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.expiryHours = expiryHours;
    }

    @Transactional
    public SettlementResponse create(UUID groupId, CreateSettlementRequest request) {
        if (request.fromUserId().equals(request.toUserId())) {
            throw new ConflictException("fromUserId and toUserId must differ");
        }
        // Fast-path idempotency check; the partial unique index is the real guard.
        if (settlementRepository.existsByGroupIdAndFromUserIdAndToUserIdAndStatus(
                groupId, request.fromUserId(), request.toUserId(), SettlementStatus.PENDING)) {
            throw new ConflictException("an active settlement already exists for this pair");
        }

        Instant now = Instant.now();
        Settlement settlement = new Settlement(UUID.randomUUID(), groupId,
                request.fromUserId(), request.toUserId(), request.amount(),
                now.plus(expiryHours, ChronoUnit.HOURS));
        try {
            settlementRepository.saveAndFlush(settlement);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("an active settlement already exists for this pair");
        }

        writeOutbox("SettlementRequested", new SettlementRequested(
                settlement.getId(), groupId, request.fromUserId(), request.toUserId(),
                request.amount(), settlement.getRequestedAt()));

        return SettlementResponse.from(settlement);
    }

    @Transactional
    public SettlementResponse confirm(UUID settlementId, UUID confirmedByUserId) {
        Settlement settlement = require(settlementId);
        settlement.confirm();
        settlementRepository.save(settlement);

        writeOutbox("SettlementConfirmed", new SettlementConfirmed(
                settlement.getId(), settlement.getGroupId(), settlement.getFromUserId(),
                settlement.getToUserId(), settlement.getAmount(),
                confirmedByUserId, settlement.getRespondedAt()));

        return SettlementResponse.from(settlement);
    }

    @Transactional
    public SettlementResponse reject(UUID settlementId, UUID rejectedByUserId, String reason) {
        Settlement settlement = require(settlementId);
        settlement.reject();
        settlementRepository.save(settlement);

        writeOutbox("SettlementRejected", new SettlementRejected(
                settlement.getId(), settlement.getGroupId(), settlement.getFromUserId(),
                rejectedByUserId, reason, settlement.getRespondedAt()));

        return SettlementResponse.from(settlement);
    }

    @Transactional(readOnly = true)
    public List<SettlementResponse> list(UUID groupId) {
        return settlementRepository.findByGroupIdOrderByRequestedAtDesc(groupId).stream()
                .map(SettlementResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SettlementResponse get(UUID settlementId) {
        return SettlementResponse.from(require(settlementId));
    }

    private Settlement require(UUID settlementId) {
        return settlementRepository.findById(settlementId)
                .orElseThrow(() -> new NotFoundException("settlement " + settlementId + " not found"));
    }

    private void writeOutbox(String eventType, Object payload) {
        try {
            outboxRepository.save(new OutboxEntry(eventType, objectMapper.writeValueAsString(payload)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("failed to serialize " + eventType + " event", e);
        }
    }
}
