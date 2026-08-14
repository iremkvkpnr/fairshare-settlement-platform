package com.irem.fairshare.expense.service;

import com.irem.fairshare.expense.config.RedisConfig;
import com.irem.fairshare.expense.dto.AddMemberRequest;
import com.irem.fairshare.expense.dto.CreateGroupRequest;
import com.irem.fairshare.expense.dto.GroupResponse;
import com.irem.fairshare.expense.dto.MemberResponse;
import com.irem.fairshare.expense.exception.NotFoundException;
import com.irem.fairshare.expense.model.Group;
import com.irem.fairshare.expense.model.GroupMember;
import com.irem.fairshare.expense.repository.GroupMemberRepository;
import com.irem.fairshare.expense.repository.GroupRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;

    public GroupService(GroupRepository groupRepository, GroupMemberRepository memberRepository) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public GroupResponse createGroup(CreateGroupRequest request) {
        Group group = new Group(UUID.randomUUID(), request.name(),
                request.currencyOrDefault(), request.createdBy());
        groupRepository.save(group);
        // Creator is the first member.
        memberRepository.save(new GroupMember(group.getId(), request.createdBy(),
                request.createdByDisplayName()));
        return GroupResponse.from(group, listMembers(group.getId()));
    }

    @Transactional(readOnly = true)
    public GroupResponse getGroup(UUID groupId) {
        Group group = requireGroup(groupId);
        return GroupResponse.from(group, listMembers(groupId));
    }

    @Transactional
    @CacheEvict(value = RedisConfig.CACHE_MEMBERS, key = "#groupId")
    public MemberResponse addMember(UUID groupId, AddMemberRequest request) {
        requireGroup(groupId);
        GroupMember member = new GroupMember(groupId, request.userId(), request.displayName());
        memberRepository.save(member);
        return MemberResponse.from(member);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.CACHE_MEMBERS, key = "#groupId")
    public void removeMember(UUID groupId, UUID userId) {
        requireGroup(groupId);
        if (!memberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new NotFoundException("member " + userId + " not in group " + groupId);
        }
        memberRepository.deleteByGroupIdAndUserId(groupId, userId);
    }

    @Cacheable(value = RedisConfig.CACHE_MEMBERS, key = "#groupId")
    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers(UUID groupId) {
        // Concrete ArrayList so the cached value round-trips through the Redis serializer.
        return new ArrayList<>(memberRepository.findByGroupId(groupId).stream()
                .map(MemberResponse::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public List<GroupResponse> listGroups() {
        return new ArrayList<>(groupRepository.findAll().stream()
                .map(g -> GroupResponse.from(g, listMembers(g.getId())))
                .toList());
    }

    public Group requireGroup(UUID groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("group " + groupId + " not found"));
    }

    public boolean isMember(UUID groupId, UUID userId) {
        return memberRepository.existsByGroupIdAndUserId(groupId, userId);
    }
}
