package com.sw.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Configuration
public class DataInitializer {
	
	@PersistenceContext
	private EntityManager entityManager;
	
	@Bean	
	public CommandLineRunner initUsers(UserDataInitializer userdataInitializer) {
		CommandLineRunner runner = (args) -> {
			userdataInitializer.initializeUsers();
		};
		
		return runner;
	}
	
}
