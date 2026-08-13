package com.irem.fairshare.expense;

import com.irem.fairshare.expense.model.OutboxEntry;
import com.irem.fairshare.expense.repository.OutboxRepository;
import com.irem.fairshare.expense.service.OutboxRelay;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxRelayTest {

    @Test
    @SuppressWarnings("unchecked")
    void marksEntryPublishedAfterBrokerAck() {
        OutboxRepository repo = mock(OutboxRepository.class);
        KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);

        OutboxEntry entry = new OutboxEntry("ExpenseCreated", "{\"x\":1}");
        when(repo.findTop50ByPublishedFalseOrderByCreatedAtAsc()).thenReturn(List.of(entry));
        when(kafka.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        new OutboxRelay(repo, kafka).relay();

        assertThat(entry.isPublished()).isTrue();
        verify(repo).save(entry);

        ArgumentCaptor<ProducerRecord<String, String>> captor = ArgumentCaptor.forClass(ProducerRecord.class);
        verify(kafka).send(captor.capture());
        assertThat(captor.getValue().headers().lastHeader("event-type").value())
                .isEqualTo("ExpenseCreated".getBytes());
    }

    @Test
    @SuppressWarnings("unchecked")
    void stopsAndDoesNotMarkPublishedWhenSendFails() {
        OutboxRepository repo = mock(OutboxRepository.class);
        KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);

        OutboxEntry first = new OutboxEntry("ExpenseCreated", "{\"x\":1}");
        OutboxEntry second = new OutboxEntry("ExpenseCreated", "{\"x\":2}");
        when(repo.findTop50ByPublishedFalseOrderByCreatedAtAsc()).thenReturn(List.of(first, second));
        when(kafka.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        new OutboxRelay(repo, kafka).relay();

        assertThat(first.isPublished()).isFalse();
        assertThat(second.isPublished()).isFalse();
        verify(repo, never()).save(any());
    }
}
