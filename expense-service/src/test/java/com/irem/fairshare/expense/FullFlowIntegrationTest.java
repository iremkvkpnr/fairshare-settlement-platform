package com.irem.fairshare.expense;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.irem.fairshare.events.SettlementConfirmed;
import com.irem.fairshare.events.SplitType;
import com.irem.fairshare.events.Topics;
import com.irem.fairshare.expense.dto.AddExpenseRequest;
import com.irem.fairshare.expense.dto.AddMemberRequest;
import com.irem.fairshare.expense.dto.BalanceResponse;
import com.irem.fairshare.expense.dto.CreateGroupRequest;
import com.irem.fairshare.expense.dto.GroupResponse;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * End-to-end test on real infrastructure (Postgres + Kafka + Redis via Testcontainers).
 * Exercises the full slice: create group, add an expense, verify the resulting balance,
 * then emit a SettlementConfirmed event and assert the debt is reduced exactly once
 * (idempotent even when the event is redelivered).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"fairshare.seed-demo-data=false", "fairshare.outbox.relay-delay-ms=300"})
@Testcontainers
class FullFlowIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"))
                    .withDatabaseName("expenses").withUsername("expenses").withPassword("expenses");

    @Container
    static final org.testcontainers.kafka.KafkaContainer KAFKA =
            new org.testcontainers.kafka.KafkaContainer(DockerImageName.parse("apache/kafka:3.8.0"));

    @Container
    static final GenericContainer<?> REDIS =
            new GenericContainer<>(DockerImageName.parse("redis:7")).withExposedPorts(6379);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    }

    @Autowired
    TestRestTemplate rest;
    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;
    @Autowired
    ObjectMapper objectMapper;

    private List<BalanceResponse> balances(UUID groupId) {
        return rest.exchange("/api/groups/" + groupId + "/balances", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<BalanceResponse>>() {
                }).getBody();
    }

    @Test
    void expenseCreatesBalanceThenSettlementConfirmedClearsItIdempotently() throws Exception {
        UUID ali = UUID.randomUUID();
        UUID ayse = UUID.randomUUID();

        // 1. Create group (Ali is creator/first member) and add Ayşe.
        GroupResponse group = rest.postForObject("/api/groups",
                new CreateGroupRequest("Trip", "TRY", ali, "Ali"), GroupResponse.class);
        UUID groupId = group.id();
        rest.postForObject("/api/groups/" + groupId + "/members",
                new AddMemberRequest(ayse, "Ayşe"), Object.class);

        // 2. Ali pays 100 split equally -> Ayşe owes Ali 50.
        rest.postForObject("/api/groups/" + groupId + "/expenses",
                new AddExpenseRequest(ali, new BigDecimal("100.00"), "Dinner",
                        SplitType.EQUAL, List.of(ali, ayse), null, "food"), Object.class);

        List<BalanceResponse> afterExpense = balances(groupId);
        assertThat(afterExpense).hasSize(1);
        assertThat(afterExpense.get(0).fromUserId()).isEqualTo(ayse);
        assertThat(afterExpense.get(0).toUserId()).isEqualTo(ali);
        assertThat(afterExpense.get(0).amount()).isEqualByComparingTo("50.00");

        // 3. Emit SettlementConfirmed (Ayşe paid Ali 50) twice on the settlement-events topic.
        UUID settlementId = UUID.randomUUID();
        SettlementConfirmed event = new SettlementConfirmed(settlementId, groupId, ayse, ali,
                new BigDecimal("50.00"), ayse, Instant.now());
        publishSettlementConfirmed(event);
        publishSettlementConfirmed(event); // redelivery

        // 4. Debt is cleared exactly once.
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(balances(groupId)).isEmpty());
    }

    private void publishSettlementConfirmed(SettlementConfirmed event) throws Exception {
        ProducerRecord<String, String> record = new ProducerRecord<>(
                Topics.SETTLEMENT_EVENTS, null, objectMapper.writeValueAsString(event));
        record.headers().add(new RecordHeader(Topics.EVENT_TYPE_HEADER,
                "SettlementConfirmed".getBytes(StandardCharsets.UTF_8)));
        kafkaTemplate.send(record).get();
    }
}
