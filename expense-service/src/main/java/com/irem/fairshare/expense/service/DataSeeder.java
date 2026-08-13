package com.irem.fairshare.expense.service;

import com.irem.fairshare.events.SplitType;
import com.irem.fairshare.expense.dto.AddExpenseRequest;
import com.irem.fairshare.expense.dto.AddMemberRequest;
import com.irem.fairshare.expense.dto.CreateGroupRequest;
import com.irem.fairshare.expense.dto.GroupResponse;
import com.irem.fairshare.expense.repository.GroupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Seeds a demo "Ev Arkadaşları" group with four members and a couple of expenses,
 * so the API is explorable immediately after {@code docker compose up}.
 * Runs only when {@code fairshare.seed-demo-data=true} and the DB is empty.
 */
@Component
@ConditionalOnProperty(name = "fairshare.seed-demo-data", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    // Stable UUIDs so demo requests are reproducible across restarts.
    private static final UUID ALI = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID AYSE = UUID.fromString("00000000-0000-0000-0000-0000000000a2");
    private static final UUID MEHMET = UUID.fromString("00000000-0000-0000-0000-0000000000a3");
    private static final UUID ZEYNEP = UUID.fromString("00000000-0000-0000-0000-0000000000a4");

    private final GroupRepository groupRepository;
    private final GroupService groupService;
    private final ExpenseService expenseService;

    public DataSeeder(GroupRepository groupRepository, GroupService groupService,
                      ExpenseService expenseService) {
        this.groupRepository = groupRepository;
        this.groupService = groupService;
        this.expenseService = expenseService;
    }

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) {
        if (groupRepository.count() > 0) {
            log.info("Demo data already present, skipping seed");
            return;
        }

        GroupResponse group = groupService.createGroup(new CreateGroupRequest(
                "Ev Arkadaşları", "TRY", ALI, "Ali"));
        UUID groupId = group.id();
        groupService.addMember(groupId, new AddMemberRequest(AYSE, "Ayşe"));
        groupService.addMember(groupId, new AddMemberRequest(MEHMET, "Mehmet"));
        groupService.addMember(groupId, new AddMemberRequest(ZEYNEP, "Zeynep"));

        expenseService.addExpense(groupId, new AddExpenseRequest(
                ALI, new BigDecimal("400.00"), "Market alışverişi", SplitType.EQUAL,
                List.of(ALI, AYSE, MEHMET, ZEYNEP), null, "grocery"));

        expenseService.addExpense(groupId, new AddExpenseRequest(
                AYSE, new BigDecimal("120.00"), "İnternet faturası", SplitType.EQUAL,
                List.of(ALI, AYSE, MEHMET, ZEYNEP), null, "utilities"));

        expenseService.addExpense(groupId, new AddExpenseRequest(
                MEHMET, new BigDecimal("300.00"), "Akşam yemeği", SplitType.EQUAL,
                List.of(ALI, MEHMET, ZEYNEP), null, "food"));

        log.info("Seeded demo group {} (Ali/Ayşe/Mehmet/Zeynep) with 3 expenses", groupId);
    }
}
