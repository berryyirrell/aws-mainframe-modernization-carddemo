package com.cardemo.repository;

import com.cardemo.model.CardXref;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardXrefRepository extends JpaRepository<CardXref, String> {

    Optional<CardXref> findByXrefAcctId(String xrefAcctId);

    List<CardXref> findAllByXrefAcctId(String xrefAcctId);

    Optional<CardXref> findByXrefCustId(String xrefCustId);
}
