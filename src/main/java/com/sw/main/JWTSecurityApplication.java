package com.sw.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EntityScan(basePackages = "com.sw.entity")
@ComponentScan(basePackages = "com.sw")
public class JWTSecurityApplication {
	
	
	public static void main(String [] args) {
		SpringApplication.run(JWTSecurityApplication.class, args);
	}
}
