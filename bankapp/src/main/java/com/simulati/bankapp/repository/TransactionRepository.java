package com.simulati.bankapp.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.simulati.bankapp.model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE (" +
           "(:type IS NULL OR :type = '' ) OR " +
           "(:type = 'FAILED' AND UPPER(t.status) = 'FAILED') OR " +
           "(:type = 'TRANSFER' AND (UPPER(t.type) = 'TRANSFER_OUT' OR UPPER(t.type) = 'TRANSFER_IN')) OR " +
           "(:type <> 'FAILED' AND :type <> 'TRANSFER' AND UPPER(t.type) = :type)) " +
           "AND t.dateTime BETWEEN :start AND :end")
    List<Transaction> findFilteredTransactions(
            @Param("type") String type,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
