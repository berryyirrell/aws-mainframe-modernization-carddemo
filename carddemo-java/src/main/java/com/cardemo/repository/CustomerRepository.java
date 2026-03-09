package com.cardemo.repository;

import com.cardemo.model.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {

    List<Customer> findByCustSsn(String custSsn);

    List<Customer> findByCustLastName(String custLastName);
}
