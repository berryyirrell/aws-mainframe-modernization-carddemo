package com.cardemo.repository;

import com.cardemo.model.UserSecurity;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserSecurityRepository extends JpaRepository<UserSecurity, String> {

    List<UserSecurity> findByUsrType(String usrType);

    Page<UserSecurity> findByUsrIdGreaterThanEqual(String usrId, Pageable pageable);
}
