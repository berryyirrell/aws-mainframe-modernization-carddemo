package com.cardemo.repository;

import com.cardemo.model.DisclosureGroup;
import com.cardemo.model.DisclosureGroupId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DisclosureGroupRepository extends JpaRepository<DisclosureGroup, DisclosureGroupId> {

    List<DisclosureGroup> findByDisAcctGroupId(String disAcctGroupId);
}
