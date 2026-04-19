package com.shrajan.audit.txn_tracker.interceptor;

import com.shrajan.audit.txn_tracker.entity.AuditLog;
import com.shrajan.audit.txn_tracker.repository.AuditLogRepository;
import com.shrajan.audit.txn_tracker.service.AuditService;
import com.shrajan.audit.txn_tracker.util.AuditUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.UUID;

@Component
public class TxnInterceptor implements HandlerInterceptor {

    @Autowired
    AuditService auditService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        long startTime = System.currentTimeMillis();
        request.setAttribute("startTime", startTime);
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
            ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {

        String txnId = (String) request.getAttribute("txnId");
        long startTime = (long) request.getAttribute("startTime");
        long executionTime = System.currentTimeMillis() - startTime;

        org.springframework.web.util.ContentCachingRequestWrapper wrappedRequest = 
            org.springframework.web.util.WebUtils.getNativeRequest(request, org.springframework.web.util.ContentCachingRequestWrapper.class);
        String requestBody = "";
        if (wrappedRequest != null) {
            requestBody = new String(wrappedRequest.getContentAsByteArray(), request.getCharacterEncoding());
        }

        org.springframework.web.util.ContentCachingResponseWrapper wrappedResponse = 
            org.springframework.web.util.WebUtils.getNativeResponse(response, org.springframework.web.util.ContentCachingResponseWrapper.class);
        String responseBody = "";
        if (wrappedResponse != null) {
            responseBody = new String(wrappedResponse.getContentAsByteArray(), response.getCharacterEncoding());
        }

        AuditLog log = new AuditLog();
        log.setTxnId(UUID.fromString(txnId));
        log.setEndpoint(request.getRequestURI());
        log.setHttpMethod(request.getMethod());
        log.setStatusCode(response.getStatus());
        log.setClientIp(request.getRemoteAddr());
        log.setExecutionTimeMs(executionTime);
        log.setStatus(AuditUtils.getAPIStatus(response.getStatus()));
        
        log.setRequestPayload(formatForJsonb(requestBody));
        log.setResponsePayload(formatForJsonb(responseBody));
        auditService.saveAuditLogAsync(log);

        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }

    private String formatForJsonb(String payload) {
        if (payload == null || payload.trim().isEmpty()) {
            return null; // DB will store NULL instead of an empty string, preventing jsonb parsing errors
        }
        String trimmed = payload.trim();
        // If it looks like valid JSON object or array, pass as is
        if ((trimmed.startsWith("{") && trimmed.endsWith("}")) || 
            (trimmed.startsWith("[") && trimmed.endsWith("]"))) {
            return payload; 
        }
        
        // It's a raw string (e.g. from your /api/test/success endpoint) or HTML error page.
        // Wrap it in a valid JSON object so Postgres jsonb accepts it natively.
        String escaped = payload.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
        return "{\"raw_text\": \"" + escaped + "\"}";
    }

}
