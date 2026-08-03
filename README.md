# SpringBoot_JWT_Security_01

**Repository:** @rahulshivsharan/SpringBoot_JWT_Security_01  
**Repo ID:** 1251617002  
**Description:** Test application for Spring Boot with JWT using Spring Security  
**Primary language composition:** Java (100%)

---

## Table of contents
- Overview
- Repository information
- Flow diagram
- Class diagram
- Module / package explanations
- How security is implemented (authentication & authorization flow)
- How to run
- Key things you can learn from this codebase
- Improvements & security notes
- References

---

## Overview
This project demonstrates how to secure a Spring Boot REST API with JSON Web Tokens (JWT) using Spring Security. Typical features:
- User authentication with username/password
- JWT token generation on successful login
- A request filter that validates JWT tokens for protected endpoints
- Stateless session management

---

## Repository information
- Owner / Repo: rahulshivsharan/SpringBoot_JWT_Security_01
- Repo ID: 1251617002
- Description: Test application for Spring Boot with JWT using Spring Security
- Language composition: Java — 100%

---

## Flow diagram
Mermaid (recommended — GitHub supports Mermaid in README):

```mermaid
flowchart LR
  Client[Client] -->|POST /auth/login\n(username + password)| AuthController[AuthController]
  AuthController -->|Validate credentials| AuthManager[AuthenticationManager / UserDetailsService]
  AuthManager -->|On success| JwtUtil[JwtUtil.generateToken()]
  JwtUtil -->|Return token| Client

  Client -->|GET /api/protected\nAuthorization: Bearer token| JwtFilter[JwtFilter]
  JwtFilter -->|Validate token via JwtUtil| SecurityContext[SecurityContext\n(UsernamePasswordAuthenticationToken)]
  SecurityContext -->|Proceed| Protected[Controller -> Service -> Repository]
  JwtFilter -->|Invalid or missing token| EntryPoint[JwtAuthenticationEntryPoint]\nEntryPoint -->|Respond 401| Client
```

Notes:
- I replaced raw angle brackets (e.g. `<token>`) with the word `token` in the Mermaid diagram to avoid HTML parsing issues in Mermaid/GitHub rendering.
- The ASCII fallback is provided below.

ASCII fallback:

Client -> AuthController (/auth/login) -> AuthenticationManager/UserDetailsService -> JwtUtil generates JWT -> Client receives token

Client -> Protected endpoint with "Authorization: Bearer <token>" -> JwtFilter validates token -> If valid, set Authentication in SecurityContext -> Controller executes. If invalid -> 401 Unauthorized.

---

## Class diagram
Mermaid class diagram (recommended):

```mermaid
classDiagram
  class AuthController {
    +ResponseEntity<?> login(LoginRequest)
  }

  class JwtUtil {
    -String secret
    +String generateToken(UserDetails)
    +Boolean validateToken(String, UserDetails)
    +String extractUsername(String)
  }

  class JwtFilter {
    +doFilterInternal(HttpServletRequest, HttpServletResponse, FilterChain)
  }

  class SecurityConfig {
    +configure(HttpSecurity)
    +AuthenticationManager authenticationManagerBean()
    +PasswordEncoder passwordEncoder()
  }

  class JwtAuthenticationEntryPoint {
    +commence(HttpServletRequest, HttpServletResponse, AuthenticationException)
  }

  class CustomUserDetailsService {
    +UserDetails loadUserByUsername(String)
  }

  class UserService {
    +Optional<User> findByUsername(String)
    +User save(User)
  }

  class UserRepository {
    +Optional<User> findByUsername(String)
  }

  class User {
    -Long id
    -String username
    -String password
    -List<Role> roles
  }

  class Role {
    -Long id
    -String name
  }

  %% Relationships
  AuthController --> JwtUtil : uses
  AuthController --> CustomUserDetailsService : authenticates via
  JwtFilter --> JwtUtil : validates token with
  JwtFilter ..> CustomUserDetailsService : loads UserDetails
  SecurityConfig --> JwtFilter : registers
  SecurityConfig --> CustomUserDetailsService : wires
  CustomUserDetailsService --> UserService : delegates
  UserService --> UserRepository : uses
  UserRepository --> User : returns
  User "1" o-- "*" Role : has
```

ASCII fallback for class relationships:
- AuthController uses JwtUtil and CustomUserDetailsService
- JwtFilter validates tokens with JwtUtil and loads user details via CustomUserDetailsService
- SecurityConfig registers JwtFilter and configures AuthenticationManager and PasswordEncoder
- CustomUserDetailsService -> UserService -> UserRepository -> User

---

## Module / package explanations
(Adapt names as they appear in your code. These are the typical responsibilities.)

- config
  - SecurityConfig (or WebSecurityConfig)
    - Configures Spring Security: HttpSecurity rules (which endpoints are public/protected), AuthenticationManager bean, PasswordEncoder, exception handling, and adds JwtFilter into the filter chain.
  - JwtAuthenticationEntryPoint
    - Handles unauthorized requests (sends 401 response).
- controller
  - AuthController (or AuthenticationController)
    - Login endpoint (usually POST /auth/login): accepts username/password, authenticates, returns JWT.
  - SampleProtectedController
    - Example of endpoints that require authentication/authorization.
- service
  - CustomUserDetailsService (implements UserDetailsService)
    - Loads user details (username, password, roles) from DB or in-memory store.
  - UserService
    - Business logic for user CRUD if present.
- util / security / jwt
  - JwtUtil (or JwtTokenProvider / JwtTokenUtil)
    - Generates JWTs, validates tokens, extracts username/claims, checks expiration.
  - JwtFilter (OncePerRequestFilter)
    - Intercepts incoming requests, extracts Bearer token from Authorization header, validates token, creates Authentication and sets SecurityContext if valid.
- repository
  - JPA repositories or DAO classes for persisting users/roles.
- model / entity / dto
  - User entity, Role entity or simple DTOs for requests/responses (LoginRequest, JwtResponse).

---

## How security is implemented — authentication & authorization flow

1. Login:
   - Client POSTs credentials to /auth/login (or similar).
   - Controller calls AuthenticationManager.authenticate() with UsernamePasswordAuthenticationToken.
   - AuthenticationManager delegates to your UserDetailsService to load user details (username, hashed password, roles).
   - If credentials are valid, controller calls JwtUtil.generateToken(UserDetails) to create a signed JWT containing subject (username) and optionally roles/claims.
   - Token returned to client in response body (and/or Authorization header).

2. Request handling:
   - For every request to protected endpoints, JwtFilter (registered once-per-request in SecurityConfig) runs early in the Spring Security filter chain.
   - JwtFilter extracts the token from the `Authorization: Bearer <token>` header.
   - JwtFilter calls JwtUtil.validateToken(token, UserDetails) which:
     - Verifies signature using the secret/key
     - Checks expiration
     - Optionally checks claims (issuer, audience)
   - If token is valid, JwtFilter creates an Authentication (e.g., UsernamePasswordAuthenticationToken) populated with user details and authorities and sets it into SecurityContextHolder.
   - Request proceeds to controller and service layers. Controller methods with @PreAuthorize or HttpSecurity path rules enforce authorization using roles/authorities in the Authentication.

3. Statelessness:
   - SecurityConfig typically sets sessionCreationPolicy(SessionCreationPolicy.STATELESS) so Spring Security won't create/maintain HTTP sessions and will rely solely on tokens.

4. Exception handling:
   - JwtAuthenticationEntryPoint handles authentication exceptions (401).
   - Optionally, an access denied handler returns 403 when the user is authenticated but not authorized.

---

## How to run
(Adjust to your repo specifics; the below is general.)

1. Build:
   - mvn clean package
2. Run:
   - mvn spring-boot:run
   - or java -jar target/<artifact>.jar
3. Test endpoints:
   - POST /auth/login with JSON: { "username": "user", "password": "pass" }
   - Use the returned token:
     - GET /api/protected with header: Authorization: Bearer <token>

---

## Key things you can learn from this codebase
- How to issue JWTs from a Spring Boot application (JwtUtil usage).
- Integration of a custom UserDetailsService with Spring Security for authentication.
- How to implement a custom OncePerRequestFilter (JwtFilter) to validate tokens on each request and populate the SecurityContext.
- How to configure HttpSecurity to protect endpoints and permit login/registration paths.
- How to make REST APIs stateless using SessionCreationPolicy.STATELESS.
- The practical use of PasswordEncoder to store hashed passwords and verify logins.
- Handling authentication exceptions and returning appropriate HTTP status codes (401/403).
- Basic structure for role-based authorization using GrantedAuthority/roles in tokens or loaded UserDetails.

---

## Improvements & security notes (recommended)
- Secrets:
  - Do NOT hard-code JWT secret in source. Use environment variables or a secrets manager (spring.config or Spring Vault).
- Token expiration & refresh:
  - Implement refresh tokens to gracefully refresh access tokens; short-lived access tokens + refresh tokens improve security.
- Token revocation:
  - JWTs are stateless; to revoke tokens you must maintain a blacklist or use short expiration times.
- Signing algorithm:
  - Prefer asymmetric signing (RS256) for production: private key to sign, public key to verify.
- Password storage:
  - Use a strong PasswordEncoder (BCryptPasswordEncoder) and a sufficiently strong strength work factor.
- HTTPS:
  - Always serve tokens over TLS to prevent token leakage.
- Claims:
  - Minimize sensitive data in JWT payload (avoid secrets or PII).
- CSRF:
  - Stateless JWTs used in Authorization header are not vulnerable to CSRF in the same way cookies are, but if you use cookies, enable CSRF protections.
- Logging:
  - Avoid logging raw tokens.
- Tests:
  - Add integration tests for authentication flow, token validation, and protected endpoints.

---

## References
- Spring Security docs: https://spring.io/projects/spring-security
- JWT RFC: https://tools.ietf.org/html/rfc7519
- Baeldung guide: "JWT with Spring Security" (search "baeldung spring security jwt")

---

If you'd like I can:
- Update this README further to match exact package & class names from your codebase if you want to grant me read access or paste the SecurityConfig / Jwt classes here.
- Add a PNG/SVG class diagram file generated from the Mermaid (if you'd like a rendered image committed to the repo).
