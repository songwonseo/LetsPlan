package com.example.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class ProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProjectApplication.class, args);
		System.out.println("네 명이 오리라.");
		System.out.println("넷의 피로 길을 열리니.");
		System.out.println("네가 바란 자의 피다.");
		System.out.println("구원자여...어머니여...");
		System.out.println("성역으로 돌아오소서.");
 		System.out.println("플래너즈...");
	}
}