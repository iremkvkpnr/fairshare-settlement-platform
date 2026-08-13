package com.irem.fairshare.expense.service;

import com.irem.fairshare.events.Topics;
import com.irem.fairshare.expense.model.OutboxEntry;
import com.irem.fairshare.expense.repository.OutboxRepository;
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

/**
 * Polls the outbox and publishes pending events to Kafka using an ack-before-publish
 * strategy: the row is marked published only after the broker acknowledges the send.
 * On failure the loop breaks so ordering is preserved and the entry is retried next tick.
 */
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
                        Topics.EXPENSE_EVENTS, null, entry.getPayload());
                record.headers().add(new RecordHeader(Topics.EVENT_TYPE_HEADER,
                        entry.getEventType().getBytes(StandardCharsets.UTF_8)));
                kafkaTemplate.send(record).get(5, TimeUnit.SECONDS); // wait for broker ack
                entry.setPublished(true);
                outboxRepository.save(entry);
            } catch (Exception e) {
                log.warn("Outbox relay failed for entry {}: {}", entry.getId(), e.getMessage());
                break; // keep ordering; retry on next tick
            }
        }
    }
}
