package com.shrajan.audit.txn_tracker.repository;

import com.shrajan.audit.txn_tracker.entity.ErrorLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLog, Long> {
}