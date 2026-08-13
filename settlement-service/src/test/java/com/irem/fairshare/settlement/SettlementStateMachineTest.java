package com.irem.fairshare.settlement;

import com.irem.fairshare.settlement.exception.InvalidStateException;
import com.irem.fairshare.settlement.model.Settlement;
import com.irem.fairshare.settlement.model.SettlementStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SettlementStateMachineTest {

    private Settlement pending() {
        return new Settlement(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), new BigDecimal("50.00"),
                Instant.now().plus(48, ChronoUnit.HOURS));
    }

    @Test
    void newSettlementIsPending() {
        assertThat(pending().getStatus()).isEqualTo(SettlementStatus.PENDING);
    }

    @Test
    void confirmMovesToConfirmedAndStampsTimes() {
        Settlement s = pending();
        s.confirm();
        assertThat(s.getStatus()).isEqualTo(SettlementStatus.CONFIRMED);
        assertThat(s.getRespondedAt()).isNotNull();
        assertThat(s.getCompletedAt()).isNotNull();
    }

    @Test
    void rejectMovesToRejected() {
        Settlement s = pending();
        s.reject();
        assertThat(s.getStatus()).isEqualTo(SettlementStatus.REJECTED);
        assertThat(s.getRespondedAt()).isNotNull();
    }

    @Test
    void expireMovesToExpired() {
        Settlement s = pending();
        s.expire();
        assertThat(s.getStatus()).isEqualTo(SettlementStatus.EXPIRED);
    }

    @Test
    void cannotConfirmATerminalSettlement() {
        Settlement s = pending();
        s.confirm();
        assertThatThrownBy(s::confirm).isInstanceOf(InvalidStateException.class);
        assertThatThrownBy(s::reject).isInstanceOf(InvalidStateException.class);
    }

    @Test
    void cannotRejectAfterConfirm() {
        Settlement s = pending();
        s.reject();
        assertThatThrownBy(s::confirm).isInstanceOf(InvalidStateException.class);
    }

    @Test
    void terminalStatesReportTerminal() {
        assertThat(SettlementStatus.PENDING.isTerminal()).isFalse();
        assertThat(SettlementStatus.CONFIRMED.isTerminal()).isTrue();
        assertThat(SettlementStatus.REJECTED.isTerminal()).isTrue();
        assertThat(SettlementStatus.EXPIRED.isTerminal()).isTrue();
    }
}
