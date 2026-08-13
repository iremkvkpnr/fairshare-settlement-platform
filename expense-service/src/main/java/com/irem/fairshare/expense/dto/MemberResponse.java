package com.irem.fairshare.expense.dto;

import com.irem.fairshare.expense.model.GroupMember;

import java.util.UUID;

public record MemberResponse(UUID userId, String displayName) {

    public static MemberResponse from(GroupMember m) {
        return new MemberResponse(m.getUserId(), m.getDisplayName());
    }
}
