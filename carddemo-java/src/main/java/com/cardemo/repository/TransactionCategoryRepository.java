package com.cardemo.repository;

import com.cardemo.model.TransactionCategory;
import com.cardemo.model.TransactionCategoryId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionCategoryRepository extends JpaRepository<TransactionCategory, TransactionCategoryId> {

    List<TransactionCategory> findByTranTypeCd(String tranTypeCd);
}
