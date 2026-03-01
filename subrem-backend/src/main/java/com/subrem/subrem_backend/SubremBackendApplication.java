package com.subrem.subrem_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class SubremBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SubremBackendApplication.class, args);
	}

}
