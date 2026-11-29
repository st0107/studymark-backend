package com.studymark;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudymarkBackendApplication {

	public static void main(String[] args) {
		System.out.println(System.getProperty("java.version"));
		System.out.println(System.getProperty("java.home"));
		SpringApplication.run(StudymarkBackendApplication.class, args);
		
	}

}
