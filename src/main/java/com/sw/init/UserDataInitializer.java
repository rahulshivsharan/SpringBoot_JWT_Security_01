package com.sw.init;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.sw.entity.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Component
public class UserDataInitializer {
	
	@PersistenceContext
	private EntityManager entityManager;
	
	private final PasswordEncoder passwordEncoder;	
	
	public UserDataInitializer(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}
	
	@Transactional
	public void initializeUsers() {
		
		Long count = entityManager.createQuery("select count(u) from User u", Long.class).getSingleResult();
		System.out.println("User count "+count);
		
		if(count == 0) {
			persistUser("rahul", "rahul@123", passwordEncoder);
			persistUser("ravi", "ravi@123", passwordEncoder);
			persistUser("ram", "ram@123", passwordEncoder);
			persistUser("ritesh", "ritesh@123", passwordEncoder);
			persistUser("ramesh", "ramesh@123", passwordEncoder);
			persistUser("rajeev", "rajeev@123", passwordEncoder);
		}
	}
	
	private void persistUser(String username, String rawPassword, PasswordEncoder passwordEncoder) {
		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(rawPassword));		
		entityManager.persist(user);
		System.out.println("user \""+username+"\", persisted");
	}
}
