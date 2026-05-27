package com.sw.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.JwtParserBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;


@Component
public class JwtUtil {
	
	@Value("${jwt.secret}")
	private String secret;
	
	@Value("${jwt.expiration-ms}")
	private long expirationMs;
	
	private Key key;
	
	@PostConstruct
	public void init() {
		this.key = Keys.hmacShaKeyFor(this.secret.getBytes(StandardCharsets.UTF_8));
	}
	
	public String generateToken(String username) {
		long expirationDuration = System.currentTimeMillis() + expirationMs;
		
		JwtBuilder jwtBuilder = Jwts.builder();
		
		String token = jwtBuilder.setSubject(username)
								.setIssuedAt(new Date())
								.setExpiration(new Date(expirationDuration))
								.signWith(this.key, SignatureAlgorithm.HS256)
								.compact();
		
		return token;
	}
	
	
	public String extractUsername(String token) {
		
		JwtParserBuilder jwtParserBuilder = Jwts.parserBuilder();
		JwtParser jwtParser = jwtParserBuilder.setSigningKey(this.key).build(); 
		String username = jwtParser.parseClaimsJws(token)
								   .getBody()
								   .getSubject();
		 
		
		return username;
	}
}
