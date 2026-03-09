package com.cardemo.repository;

import com.cardemo.model.Transaction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    List<Transaction> findByTranCardNum(String tranCardNum);

    Page<Transaction> findByTranIdGreaterThanEqual(String tranId, Pageable pageable);

    Page<Transaction> findByTranIdLessThanEqual(String tranId, Pageable pageable);

    @Query("SELECT t FROM Transaction t ORDER BY t.tranId DESC")
    Page<Transaction> findTopByOrderByTranIdDesc(Pageable pageable);

    Optional<Transaction> findFirstByOrderByTranIdDesc();
}
