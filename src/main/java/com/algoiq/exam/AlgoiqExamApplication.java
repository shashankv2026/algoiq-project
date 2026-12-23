package com.algoiq.exam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class AlgoiqExamApplication {

	public static void main(String[] args) {
		SpringApplication.run(AlgoiqExamApplication.class, args);
	}

}
