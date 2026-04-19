package com.shrajan.audit.txn_tracker.service;

import com.shrajan.audit.txn_tracker.entity.AuditLog;
import com.shrajan.audit.txn_tracker.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    @Autowired
    AuditLogRepository auditLogRepository;

    @Async
    public void saveAuditLogAsync(AuditLog auditLog){
        try{
            auditLogRepository.save(auditLog);
        }catch (DataAccessException e){
            System.out.println("error occured "+e.getMessage());
        }
    }

}
