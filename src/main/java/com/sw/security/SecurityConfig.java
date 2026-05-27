package com.sw.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
	
	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
	
	public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
		this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
		
		http.csrf((csrf) -> {
			csrf.disable();
		}).exceptionHandling((ex) ->{ 
			ex.authenticationEntryPoint(jwtAuthenticationEntryPoint); // When we have invalid token
		}).sessionManagement((session) -> {
			session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);		
		}).authorizeHttpRequests((auth) -> {
		
			auth.requestMatchers("/auth/**").permitAll()
											.anyRequest()
											.authenticated();
		
		}).addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class); // this ensures JWT is checked before Spring's Auth Filter
		
		return http.build();
	}
}
