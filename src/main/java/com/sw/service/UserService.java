package com.sw.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.sw.repo.UserRepository;
import com.sw.vo.UserVO;

@Service
public class UserService {
	
	private UserRepository userRepository;
	
	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
	
	public List<UserVO> getAllUsers(){
		return this.userRepository.getAllUsers();
	}
	
	
	public UserVO findByUserName(String username){
		UserVO user = this.userRepository.findByUsername(username)
										 .orElseThrow(() -> new RuntimeException("User not found"));		
		return user;
	}
	
	public UserDetails loadUserByUsername(String username) {
		try {
			
			UserVO vo = this.findByUserName(username);
			
			UserDetails userDetails = User.withUsername(vo.getUsername())
										  .password(vo.getPassword())
										  .authorities("TEST_ROLE") // We can later add roles properly
										  .build();
			return userDetails;
		}catch(Exception e) {
			throw new RuntimeException("Unable to load userdetails for authentication ",e);
		}
	}
}
