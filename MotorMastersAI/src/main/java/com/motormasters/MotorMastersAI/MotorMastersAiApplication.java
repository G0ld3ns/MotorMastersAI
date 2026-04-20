package com.motormasters.MotorMastersAI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class MotorMastersAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MotorMastersAiApplication.class, args);
	}

}
