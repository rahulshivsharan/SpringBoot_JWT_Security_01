package com.sw.security;

import java.io.IOException;

import org.springframework.security.authentication.AuthenticationDetailsSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sw.service.UserService;
import com.sw.vo.UserVO;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
	
	private final JwtUtil jwtUtil;
	private final UserService userService;
	
	public JwtAuthenticationFilter(JwtUtil jwtUtil, UserService userService) {
		this.jwtUtil = jwtUtil;
		this.userService = userService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		// 1. Get Authorization header
		final String authHeader = request.getHeader("Authorization");
		
		String username = null;
		String jwtToken = null;
		
		// 2. Check Bearer token
		if(authHeader != null && authHeader.startsWith("Bearer ")) {
			jwtToken = authHeader.substring(7);
			try {
				username = jwtUtil.extractUsername(jwtToken);
			}catch(Exception e) {
				// invalid authentication continue without authentication
				System.out.println("Invalid JWT Token");
			}
		}
		
		// 3. Authenticate user if not already authenticated
		SecurityContext securityCtx = SecurityContextHolder.getContext();
		if(username != null && securityCtx.getAuthentication() == null) {
			UserDetails userDetails = this.userService.loadUserByUsername(username);
			
			
			// 4. Create Authentication Token
			UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, 
																									null, 
																									userDetails.getAuthorities());
			
			AuthenticationDetailsSource<HttpServletRequest, WebAuthenticationDetails> authDetailSource = new WebAuthenticationDetailsSource();
			WebAuthenticationDetails webAuthDetails = authDetailSource.buildDetails(request);
			authToken.setDetails(webAuthDetails);
			
			// 5. Set authentication in Context
			securityCtx.setAuthentication(authToken);
			
		}
		
		// 6. Continue filter chain
		filterChain.doFilter(request, response);
	}
	
}
