package com.uallace.ziplink_core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ZiplinkCoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(ZiplinkCoreApplication.class, args);
	}

}
