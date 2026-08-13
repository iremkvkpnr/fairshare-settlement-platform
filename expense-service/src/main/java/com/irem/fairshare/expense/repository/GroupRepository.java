package com.irem.fairshare.expense.repository;

import com.irem.fairshare.expense.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GroupRepository extends JpaRepository<Group, UUID> {
}
