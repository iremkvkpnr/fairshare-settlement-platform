package com.irem.fairshare.expense.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irem.fairshare.events.ExpenseCreated;
import com.irem.fairshare.events.ExpenseDeleted;
import com.irem.fairshare.expense.dto.AddExpenseRequest;
import com.irem.fairshare.expense.dto.ExpenseResponse;
import com.irem.fairshare.expense.exception.NotFoundException;
import com.irem.fairshare.expense.exception.ValidationException;
import com.irem.fairshare.expense.model.Expense;
import com.irem.fairshare.expense.model.ExpenseShare;
import com.irem.fairshare.expense.model.OutboxEntry;
import com.irem.fairshare.expense.repository.ExpenseRepository;
import com.irem.fairshare.expense.repository.ExpenseShareRepository;
import com.irem.fairshare.expense.repository.OutboxRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseShareRepository shareRepository;
    private final OutboxRepository outboxRepository;
    private final GroupService groupService;
    private final SplitCalculator splitCalculator;
    private final BalanceService balanceService;
    private final ObjectMapper objectMapper;

    public ExpenseService(ExpenseRepository expenseRepository,
                          ExpenseShareRepository shareRepository,
                          OutboxRepository outboxRepository,
                          GroupService groupService,
                          SplitCalculator splitCalculator,
                          BalanceService balanceService,
                          ObjectMapper objectMapper) {
        this.expenseRepository = expenseRepository;
        this.shareRepository = shareRepository;
        this.outboxRepository = outboxRepository;
        this.groupService = groupService;
        this.splitCalculator = splitCalculator;
        this.balanceService = balanceService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ExpenseResponse addExpense(UUID groupId, AddExpenseRequest request) {
        groupService.requireGroup(groupId);
        validateMembers(groupId, request.payerId(), request.participantIds());

        Map<UUID, BigDecimal> shares = splitCalculator.calculate(
                request.amount(), request.participantIds(),
                request.splitType(), request.customShares());

        Expense expense = new Expense(UUID.randomUUID(), groupId, request.payerId(),
                request.amount(), safeDescription(request.description()),
                request.splitType(), request.category());
        expenseRepository.save(expense);

        shares.forEach((userId, share) ->
                shareRepository.save(new ExpenseShare(expense.getId(), userId, share)));

        // Everyone but the payer owes the payer their share.
        shares.forEach((userId, share) -> {
            if (!userId.equals(request.payerId())) {
                balanceService.addDebt(groupId, userId, request.payerId(), share);
            }
        });

        writeOutbox("ExpenseCreated", new ExpenseCreated(
                expense.getId(), groupId, request.payerId(), request.amount(),
                expense.getDescription(), request.participantIds(), request.splitType(),
                shares, expense.getCreatedAt()));

        return ExpenseResponse.from(expense, shares);
    }

    @Transactional(readOnly = true)
    public Page<ExpenseResponse> listExpenses(UUID groupId, Pageable pageable) {
        groupService.requireGroup(groupId);
        return expenseRepository
                .findByGroupIdAndDeletedFalseOrderByCreatedAtDesc(groupId, pageable)
                .map(e -> ExpenseResponse.from(e, loadShares(e.getId())));
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(UUID groupId, UUID expenseId) {
        Expense expense = requireExpense(groupId, expenseId);
        return ExpenseResponse.from(expense, loadShares(expenseId));
    }

    @Transactional
    public void deleteExpense(UUID groupId, UUID expenseId) {
        Expense expense = requireExpense(groupId, expenseId);
        if (expense.isDeleted()) {
            return;
        }
        // Compensate: reverse the debts this expense created.
        for (ExpenseShare share : shareRepository.findByExpenseId(expenseId)) {
            if (!share.getUserId().equals(expense.getPayerId())) {
                balanceService.reduceDebt(groupId, share.getUserId(),
                        expense.getPayerId(), share.getShareAmount());
            }
        }
        expense.setDeleted(true);
        expenseRepository.save(expense);

        writeOutbox("ExpenseDeleted",
                new ExpenseDeleted(expenseId, groupId, Instant.now()));
    }

    private void validateMembers(UUID groupId, UUID payerId, List<UUID> participantIds) {
        if (!groupService.isMember(groupId, payerId)) {
            throw new ValidationException("payer " + payerId + " is not a member of group " + groupId);
        }
        for (UUID uid : participantIds) {
            if (!groupService.isMember(groupId, uid)) {
                throw new ValidationException("participant " + uid + " is not a member of group " + groupId);
            }
        }
    }

    private Map<UUID, BigDecimal> loadShares(UUID expenseId) {
        Map<UUID, BigDecimal> shares = new LinkedHashMap<>();
        shareRepository.findByExpenseId(expenseId)
                .forEach(s -> shares.put(s.getUserId(), s.getShareAmount()));
        return shares;
    }

    private Expense requireExpense(UUID groupId, UUID expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new NotFoundException("expense " + expenseId + " not found"));
        if (!expense.getGroupId().equals(groupId)) {
            throw new NotFoundException("expense " + expenseId + " not in group " + groupId);
        }
        return expense;
    }

    private void writeOutbox(String eventType, Object payload) {
        try {
            outboxRepository.save(new OutboxEntry(eventType, objectMapper.writeValueAsString(payload)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("failed to serialize " + eventType + " event", e);
        }
    }

    private String safeDescription(String description) {
        return (description == null || description.isBlank()) ? "(no description)" : description;
    }
}
