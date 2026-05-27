package com.sw.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sw.security.JwtUtil;
import com.sw.service.UserService;
import com.sw.vo.LoginRequest;
import com.sw.vo.UserVO;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final UserService userService;	
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	
	public AuthController(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
		this.userService = userService;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
	}
	
	@PostMapping("/login")
	public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request){
		
		UserVO userVO = userService.findByUserName(request.getUsername());
		
		
		if(!passwordEncoder.matches(request.getPassword(), userVO.getPassword())) {
			throw new RuntimeException("Invalid Credentials");
		}
		
		String token = jwtUtil.generateToken(userVO.getUsername());
		
		Map<String, String> tokenMap = new HashMap<String, String>();
		tokenMap.put("token", token);
		tokenMap.put("type", "Bearer");
		
		return new ResponseEntity<Map<String, String>>(tokenMap, HttpStatus.OK);
	}
}
