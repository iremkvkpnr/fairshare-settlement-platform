package com.irem.fairshare.expense.dto;

import com.irem.fairshare.expense.model.Group;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GroupResponse(
        UUID id,
        String name,
        String currency,
        UUID createdBy,
        Instant createdAt,
        List<MemberResponse> members
) {
    public static GroupResponse from(Group group, List<MemberResponse> members) {
        return new GroupResponse(group.getId(), group.getName(), group.getCurrency(),
                group.getCreatedBy(), group.getCreatedAt(), members);
    }
}
