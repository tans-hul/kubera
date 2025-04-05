package com.example.Kubera;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class KuberaApplication {

	private static final Logger logger = LoggerFactory.getLogger(KuberaApplication.class);

	public static void main(String[] args) {
		logger.info("Starting Kubera Application...");
		SpringApplication.run(KuberaApplication.class, args);
		logger.info("Kubera Application started successfully");
	}

}
