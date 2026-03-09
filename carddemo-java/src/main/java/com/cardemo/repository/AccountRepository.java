package com.cardemo.repository;

import com.cardemo.model.Account;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    List<Account> findByActiveStatus(String activeStatus);

    Page<Account> findByAcctIdGreaterThanEqual(String acctId, Pageable pageable);

    List<Account> findByGroupId(String groupId);
}
