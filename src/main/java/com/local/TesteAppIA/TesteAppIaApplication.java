package com.local.TesteAppIA;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TesteAppIaApplication {

	private static final Logger logger = LogManager.getLogger(TesteAppIaApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(TesteAppIaApplication.class, args);

		logger.info("Aplicacao iniciada.");

	}

}
