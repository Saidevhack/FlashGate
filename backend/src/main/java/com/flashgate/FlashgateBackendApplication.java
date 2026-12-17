package com.flashgate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FlashgateBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlashgateBackendApplication.class, args);
	}

}
