package com.shrajan.audit.txn_tracker.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private static final Logger logger = LoggerFactory.getLogger(TestController.class);

    @GetMapping("/success")
    public String testEndpoint() {
        logger.info("Handling success endpoint!");
        return "Transaction Tracker Test Endpoint is working!";
    }

    @GetMapping("/error")
    public String testError() {
        throw new RuntimeException("Test exception");
    }
}
