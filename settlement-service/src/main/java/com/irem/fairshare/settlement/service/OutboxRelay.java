package com.irem.fairshare.settlement.service;

import com.irem.fairshare.events.Topics;
import com.irem.fairshare.settlement.model.OutboxEntry;
import com.irem.fairshare.settlement.repository.OutboxRepository;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Relays settlement events to Kafka with ack-before-publish semantics. */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxRelay(OutboxRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${fairshare.outbox.relay-delay-ms:500}")
    @Transactional
    public void relay() {
        List<OutboxEntry> pending = outboxRepository.findTop50ByPublishedFalseOrderByCreatedAtAsc();
        for (OutboxEntry entry : pending) {
            try {
                ProducerRecord<String, String> record = new ProducerRecord<>(
                        Topics.SETTLEMENT_EVENTS, null, entry.getPayload());
                record.headers().add(new RecordHeader(Topics.EVENT_TYPE_HEADER,
                        entry.getEventType().getBytes(StandardCharsets.UTF_8)));
                kafkaTemplate.send(record).get(5, TimeUnit.SECONDS);
                entry.setPublished(true);
                outboxRepository.save(entry);
            } catch (Exception e) {
                log.warn("Settlement outbox relay failed for entry {}: {}", entry.getId(), e.getMessage());
                break;
            }
        }
    }
}
