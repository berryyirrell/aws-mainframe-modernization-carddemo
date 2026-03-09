package com.cardemo.repository;

import com.cardemo.model.Card;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardRepository extends JpaRepository<Card, String> {

    List<Card> findByCardAcctId(String cardAcctId);

    Page<Card> findByCardAcctId(String cardAcctId, Pageable pageable);

    Page<Card> findByCardNumGreaterThanEqual(String cardNum, Pageable pageable);
}
