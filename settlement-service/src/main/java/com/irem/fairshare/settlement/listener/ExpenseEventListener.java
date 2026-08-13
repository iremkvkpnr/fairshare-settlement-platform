package com.irem.fairshare.settlement.listener;

import com.irem.fairshare.events.Topics;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Observes expense-events so settlement-service is aware of debt activity in the group.
 * Currently an observability hook; future work can pre-stage suggested settlements here.
 */
@Component
public class ExpenseEventListener {

    private static final Logger log = LoggerFactory.getLogger(ExpenseEventListener.class);

    @KafkaListener(topics = Topics.EXPENSE_EVENTS, groupId = "settlement-expense-observer")
    public void onExpenseEvent(ConsumerRecord<String, String> record) {
        String eventType = headerValue(record, Topics.EVENT_TYPE_HEADER);
        log.debug("settlement-service observed expense event: {}", eventType);
    }

    private String headerValue(ConsumerRecord<String, String> record, String key) {
        Header header = record.headers().lastHeader(key);
        return header == null ? "unknown" : new String(header.value(), StandardCharsets.UTF_8);
    }
}
