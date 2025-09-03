# OAuth2 Configuration for OrdersService

## Task 13: OAuth2 Setup for OrdersService (4 marks)

### 1. Overview

This document outlines the OAuth2 configuration implemented for the OrdersService REST API, providing secure authentication and authorization for client applications accessing order management endpoints.

### 2. OAuth2 Architecture

#### 2.1 Authorization Server

**Spring Authorization Server Configuration:**
```java
@Configuration
@EnableAuthorizationServer
public class AuthorizationServerConfig extends AuthorizationServerConfigurerAdapter {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Override
    public void configure(ClientDetailsServiceConfigurer clients) throws Exception {
        clients.inMemory()
            .withClient("web-client")
                .secret(passwordEncoder.encode("web-secret"))
                .scopes("read", "write")
                .authorizedGrantTypes("password", "refresh_token", "authorization_code")
                .accessTokenValiditySeconds(3600)
                .refreshTokenValiditySeconds(86400)
            .and()
            .withClient("mobile-client")
                .secret(passwordEncoder.encode("mobile-secret"))
                .scopes("read", "write")
                .authorizedGrantTypes("password", "refresh_token")
                .accessTokenValiditySeconds(7200)
                .refreshTokenValiditySeconds(172800);
    }
    
    @Override
    public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
        endpoints
            .authenticationManager(authenticationManager)
            .userDetailsService(userDetailsService)
            .tokenStore(tokenStore())
            .accessTokenConverter(accessTokenConverter());
    }
}
```

#### 2.2 Resource Server

**Spring Resource Server Configuration:**
```java
@Configuration
@EnableResourceServer
public class ResourceServerConfig extends ResourceServerConfigurerAdapter {
    
    @Override
    public void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/api/v1/orders/health").permitAll()
                .antMatchers(HttpMethod.POST, "/api/v1/orders").hasAnyRole("USER", "ADMIN")
                .antMatchers(HttpMethod.GET, "/api/v1/orders/**").hasAnyRole("USER", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/v1/orders/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/v1/orders/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            .and()
            .oauth2ResourceServer()
                .jwt()
                .jwtAuthenticationConverter(jwtAuthenticationConverter());
    }
    
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");
        
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }
}
```

### 3. JWT Token Configuration

#### 3.1 JWT Token Store

**JWT Configuration:**
```java
@Configuration
public class JwtConfig {
    
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    @Bean
    public JwtAccessTokenConverter accessTokenConverter() {
        JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
        converter.setSigningKey(jwtSecret);
        return converter;
    }
    
    @Bean
    public TokenStore tokenStore() {
        return new JwtTokenStore(accessTokenConverter());
    }
    
    @Bean
    public JwtTokenEnhancer jwtTokenEnhancer() {
        return new JwtTokenEnhancer();
    }
}
```

#### 3.2 JWT Token Enhancement

**Custom Token Enhancement:**
```java
@Component
public class JwtTokenEnhancer implements TokenEnhancer {
    
    @Override
    public OAuth2AccessToken enhance(OAuth2AccessToken accessToken, OAuth2Authentication authentication) {
        if (accessToken instanceof DefaultOAuth2AccessToken) {
            DefaultOAuth2AccessToken token = (DefaultOAuth2AccessToken) accessToken;
            
            Map<String, Object> additionalInfo = new HashMap<>();
            additionalInfo.put("user_id", authentication.getName());
            additionalInfo.put("authorities", authentication.getAuthorities());
            additionalInfo.put("client_id", authentication.getOAuth2Request().getClientId());
            
            token.setAdditionalInformation(additionalInfo);
        }
        return accessToken;
    }
}
```

### 4. User Management

#### 4.1 User Details Service

**Custom User Details Service:**
```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        return org.springframework.security.core.userdetails.User
            .withUsername(user.getUsername())
            .password(user.getPassword())
            .authorities(user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .collect(Collectors.toList()))
            .accountExpired(false)
            .accountLocked(false)
            .credentialsExpired(false)
            .disabled(user.isEnabled())
            .build();
    }
}
```

#### 4.2 User Entity

**User Model:**
```java
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false)
    private boolean enabled = true;
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    
    // Getters and setters
}
```

### 5. Security Configuration

#### 5.1 Web Security Configuration

**Spring Security Configuration:**
```java
@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder);
    }
    
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

#### 5.2 CORS Configuration

**CORS Policy:**
```java
@Configuration
public class CorsConfig {
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "https://globalbooks.com"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

### 6. Client Configuration

#### 6.1 Web Client Configuration

**Angular/React Client:**
```typescript
// OAuth2 Client Configuration
export class OAuth2Service {
    private readonly clientId = 'web-client';
    private readonly clientSecret = 'web-secret';
    private readonly tokenEndpoint = 'http://localhost:8081/oauth/token';
    
    async getAccessToken(username: string, password: string): Promise<string> {
        const body = new URLSearchParams();
        body.set('grant_type', 'password');
        body.set('username', username);
        body.set('password', password);
        body.set('client_id', this.clientId);
        body.set('client_secret', this.clientSecret);
        
        const response = await fetch(this.tokenEndpoint, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: body.toString()
        });
        
        const tokenResponse = await response.json();
        return tokenResponse.access_token;
    }
}
```

#### 6.2 Mobile Client Configuration

**Android/iOS Client:**
```java
// Android OAuth2 Client
public class OAuth2Client {
    private static final String CLIENT_ID = "mobile-client";
    private static final String CLIENT_SECRET = "mobile-secret";
    private static final String TOKEN_ENDPOINT = "http://localhost:8081/oauth/token";
    
    public String getAccessToken(String username, String password) {
        // Implementation for mobile client
        // Using OkHttp or similar HTTP client
    }
}
```

### 7. Testing and Validation

#### 7.1 OAuth2 Token Request

**Token Request Example:**
```bash
curl -X POST http://localhost:8081/oauth/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password&username=user@example.com&password=password&client_id=web-client&client_secret=web-secret"
```

**Token Response:**
```json
{
  "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "bearer",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expires_in": 3600,
  "scope": "read write",
  "user_id": "user@example.com",
  "authorities": ["ROLE_USER"]
}
```

#### 7.2 Protected Resource Access

**API Request with Token:**
```bash
curl -X GET http://localhost:8081/api/v1/orders/123 \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 8. Security Best Practices

#### 8.1 Implementation Guidelines

- Use HTTPS for all OAuth2 endpoints
- Implement proper token expiration
- Use secure password encoding (BCrypt)
- Implement rate limiting
- Regular security audits

#### 8.2 Configuration Security

- Secure client secrets
- Implement proper logging
- Monitor authentication events
- Regular token rotation
- Access control enforcement

This OAuth2 configuration provides comprehensive security for the OrdersService, ensuring proper authentication and authorization through industry-standard OAuth2 mechanisms with JWT token support. 