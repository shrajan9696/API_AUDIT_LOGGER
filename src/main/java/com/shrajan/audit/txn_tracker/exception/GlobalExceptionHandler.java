package com.shrajan.audit.txn_tracker.exception;


import com.shrajan.audit.txn_tracker.entity.ErrorLog;
import com.shrajan.audit.txn_tracker.repository.ErrorLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private ErrorLogRepository errorLogRepository;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex, HttpServletRequest request){
        // 🔹 Get txnId from request
        String txnIdStr = (String) request.getAttribute("txnId");

        UUID txnId = null;
        if (txnIdStr != null) {
            txnId = UUID.fromString(txnIdStr);
        }

        // 🔹 Convert stacktrace to String
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        String stackTrace = sw.toString();

        // 🔹 Build ErrorLog
        ErrorLog errorLog = new ErrorLog();
        errorLog.setTxnId(txnId);
        errorLog.setErrorCode("INTERNAL_SERVER_ERROR");
        errorLog.setErrorMessage(ex.getMessage());
        errorLog.setErrorDescription(ex.getClass().getName());
        errorLog.setStackTrace(stackTrace);
        errorLog.setClientIp(request.getRemoteAddr());

        // 🔹 Save to DB
        errorLogRepository.save(errorLog);

        // 🔹 Return response (simple for now)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("something went wrong "+txnId);
    }
}
