package com.shrajan.audit.txn_tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TxnTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TxnTrackerApplication.class, args);
	}

}
