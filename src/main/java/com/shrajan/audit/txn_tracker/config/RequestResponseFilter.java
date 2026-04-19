package com.shrajan.audit.txn_tracker.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;


import java.io.IOException;

@Component
public class RequestResponseFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String txnId = java.util.UUID.randomUUID().toString();
        MDC.put("txnId", txnId);
        request.setAttribute("txnId", txnId);
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, 1024*102);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        try{
            filterChain.doFilter(wrappedRequest, wrappedResponse);
            wrappedResponse.copyBodyToResponse();
        } finally {
            MDC.clear();
        }


    }
}
