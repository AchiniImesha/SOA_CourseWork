# OAuth2 Setup for OrdersService

## 1. OAuth2 Overview

### 1.1 OAuth2 Implementation
The OrdersService implements OAuth2 for secure API access, providing:
- **Authorization Server**: Issues access tokens to clients
- **Resource Server**: Protects API endpoints
- **Client Credentials**: Supports multiple client types
- **Token Management**: JWT-based access tokens
- **Scope-based Access**: Granular permission control

### 1.2 OAuth2 Flow Types
- **Client Credentials Flow**: For service-to-service communication
- **Resource Owner Password Flow**: For trusted applications
- **Authorization Code Flow**: For web applications
- **Implicit Flow**: For single-page applications

## 2. Spring Security OAuth2 Configuration

### 2.1 Dependencies
```xml
<!-- pom.xml -->
<dependencies>
    <!-- Spring Security OAuth2 -->
    <dependency>
        <groupId>org.springframework.security.oauth2</groupId>
        <artifactId>spring-security-oauth2</artifactId>
        <version>2.5.2.RELEASE</version>
    </dependency>
    
    <!-- Spring Security OAuth2 JOSE -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-jwt</artifactId>
        <version>1.1.1.RELEASE</version>
    </dependency>
    
    <!-- Spring Security OAuth2 Resource Server -->
    <dependency>
        <groupId>org.springframework.security.oauth2</groupId>
        <artifactId>spring-security-oauth2-resource-server</artifactId>
        <version>5.7.1</version>
    </dependency>
    
    <!-- Spring Security OAuth2 JOSE -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-oauth2-jose</artifactId>
        <version>5.7.1</version>
    </dependency>
</dependencies>
```

### 2.2 Security Configuration
```java
// SecurityConfig.java
package com.globalbooks.orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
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
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                .antMatchers("/oauth2/**", "/auth/**").permitAll()
                .antMatchers("/actuator/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.GET, "/orders/**").hasAnyRole("USER", "ADMIN", "API_USER")
                .antMatchers(HttpMethod.POST, "/orders/**").hasAnyRole("USER", "ADMIN", "API_USER")
                .antMatchers(HttpMethod.PUT, "/orders/**").hasAnyRole("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/orders/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            .oauth2ResourceServer()
                .jwt()
                .jwtAuthenticationConverter(jwtAuthenticationConverter());
    }
}
```

## 3. Authorization Server Configuration

### 3.1 Authorization Server Config
```java
// AuthorizationServerConfig.java
package com.globalbooks.orders.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.config.annotation.configurers.ClientDetailsServiceConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.AuthorizationServerConfigurerAdapter;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableAuthorizationServer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerEndpointsConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerSecurityConfigurer;
import org.springframework.security.oauth2.provider.token.TokenEnhancer;
import org.springframework.security.oauth2.provider.token.TokenEnhancerChain;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JwtAccessTokenConverter;
import org.springframework.security.oauth2.provider.token.store.JwtTokenStore;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Arrays;

@Configuration
@EnableAuthorizationServer
public class AuthorizationServerConfig extends AuthorizationServerConfigurerAdapter {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Bean
    public JwtAccessTokenConverter accessTokenConverter() {
        JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
        converter.setSigningKey("globalbooks-secret-key-2024");
        return converter;
    }
    
    @Bean
    public TokenStore tokenStore() {
        return new JwtTokenStore(accessTokenConverter());
    }
    
    @Bean
    public TokenEnhancer tokenEnhancer() {
        return (accessToken, authentication) -> {
            // Add custom claims to JWT token
            accessToken.getAdditionalInformation().put("service", "orders-service");
            accessToken.getAdditionalInformation().put("issued_at", System.currentTimeMillis());
            return accessToken;
        };
    }
    
    @Override
    public void configure(ClientDetailsServiceConfigurer clients) throws Exception {
        clients.inMemory()
            .withClient("web-client")
                .secret(passwordEncoder.encode("web-secret"))
                .authorizedGrantTypes("password", "authorization_code", "refresh_token")
                .scopes("read", "write")
                .accessTokenValiditySeconds(3600) // 1 hour
                .refreshTokenValiditySeconds(86400) // 24 hours
                .authorities("ROLE_CLIENT")
            .and()
            .withClient("api-client")
                .secret(passwordEncoder.encode("api-secret"))
                .authorizedGrantTypes("client_credentials")
                .scopes("read", "write")
                .accessTokenValiditySeconds(7200) // 2 hours
                .authorities("ROLE_API_CLIENT")
            .and()
            .withClient("admin-client")
                .secret(passwordEncoder.encode("admin-secret"))
                .authorizedGrantTypes("password", "client_credentials")
                .scopes("read", "write", "admin")
                .accessTokenValiditySeconds(1800) // 30 minutes
                .authorities("ROLE_ADMIN_CLIENT");
    }
    
    @Override
    public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
        TokenEnhancerChain enhancerChain = new TokenEnhancerChain();
        enhancerChain.setTokenEnhancers(Arrays.asList(tokenEnhancer(), accessTokenConverter()));
        
        endpoints
            .authenticationManager(authenticationManager)
            .tokenStore(tokenStore())
            .accessTokenConverter(accessTokenConverter())
            .tokenEnhancer(enhancerChain);
    }
    
    @Override
    public void configure(AuthorizationServerSecurityConfigurer security) throws Exception {
        security
            .tokenKeyAccess("permitAll()")
            .checkTokenAccess("isAuthenticated()")
            .allowFormAuthenticationForClients();
    }
}
```

### 3.2 Resource Server Configuration
```java
// ResourceServerConfig.java
package com.globalbooks.orders.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.security.config.annotation.web.configuration.ResourceServerConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;

@Configuration
@EnableResourceServer
public class ResourceServerConfig extends ResourceServerConfigurerAdapter {
    
    @Override
    public void configure(HttpSecurity http) throws Exception {
        http
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                .antMatchers("/oauth2/**", "/auth/**").permitAll()
                .antMatchers("/actuator/**").hasRole("ADMIN")
                .antMatchers(HttpMethod.GET, "/orders/**").hasAnyRole("USER", "ADMIN", "API_USER")
                .antMatchers(HttpMethod.POST, "/orders/**").hasAnyRole("USER", "ADMIN", "API_USER")
                .antMatchers(HttpMethod.PUT, "/orders/**").hasAnyRole("ADMIN")
                .antMatchers(HttpMethod.DELETE, "/orders/**").hasRole("ADMIN")
                .anyRequest().authenticated();
    }
}
```

## 4. OAuth2 Endpoints

### 4.1 Token Endpoint
```java
// TokenController.java
package com.globalbooks.orders.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.endpoint.TokenEndpoint;
import org.springframework.security.oauth2.provider.endpoint.TokenEndpoint;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/oauth2")
public class TokenController {
    
    @Autowired
    private TokenEndpoint tokenEndpoint;
    
    @PostMapping("/token")
    public ResponseEntity<OAuth2AccessToken> postAccessToken(
            Principal principal,
            @RequestParam Map<String, String> parameters) throws HttpRequestMethodNotSupportedException {
        
        return tokenEndpoint.postAccessToken(principal, parameters);
    }
    
    @GetMapping("/token")
    public ResponseEntity<OAuth2AccessToken> getAccessToken(
            Principal principal,
            @RequestParam Map<String, String> parameters) throws HttpRequestMethodNotSupportedException {
        
        return tokenEndpoint.getAccessToken(principal, parameters);
    }
}
```

### 4.2 Authorization Endpoint
```java
// AuthorizationController.java
package com.globalbooks.orders.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.endpoint.AuthorizationEndpoint;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/oauth2")
public class AuthorizationController {
    
    @Autowired
    private AuthorizationEndpoint authorizationEndpoint;
    
    @GetMapping("/authorize")
    public ResponseEntity<String> authorize(
            Principal principal,
            @RequestParam Map<String, String> parameters) throws HttpRequestMethodNotSupportedException {
        
        return authorizationEndpoint.authorize(principal, parameters);
    }
    
    @PostMapping("/authorize")
    public ResponseEntity<String> authorizePost(
            Principal principal,
            @RequestParam Map<String, String> parameters) throws HttpRequestMethodNotSupportedException {
        
        return authorizationEndpoint.authorize(principal, parameters);
    }
}
```

## 5. JWT Token Configuration

### 5.1 JWT Token Store
```java
// JwtTokenStoreConfig.java
package com.globalbooks.orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JwtTokenStore;
import org.springframework.security.oauth2.provider.token.store.JwtAccessTokenConverter;
import org.springframework.security.oauth2.provider.token.store.KeyStoreKeyFactory;
import org.springframework.core.io.ClassPathResource;
import java.security.KeyPair;

@Configuration
public class JwtTokenStoreConfig {
    
    @Bean
    public JwtAccessTokenConverter accessTokenConverter() {
        JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
        
        // For development - use symmetric key
        converter.setSigningKey("globalbooks-secret-key-2024-very-long-and-secure");
        
        // For production - use asymmetric key pair
        // KeyStoreKeyFactory keyStoreKeyFactory = new KeyStoreKeyFactory(
        //     new ClassPathResource("keystore.jks"), "keystore-pass".toCharArray());
        // KeyPair keyPair = keyStoreKeyFactory.getKeyPair("jwt", "jwt-pass".toCharArray());
        // converter.setKeyPair(keyPair);
        
        return converter;
    }
    
    @Bean
    public TokenStore tokenStore() {
        return new JwtTokenStore(accessTokenConverter());
    }
}
```

### 5.2 Custom Token Enhancer
```java
// CustomTokenEnhancer.java
package com.globalbooks.orders.config;

import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.token.TokenEnhancer;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class CustomTokenEnhancer implements TokenEnhancer {
    
    @Override
    public OAuth2AccessToken enhance(OAuth2AccessToken accessToken, OAuth2Authentication authentication) {
        Map<String, Object> additionalInfo = new HashMap<>();
        
        // Add custom claims
        additionalInfo.put("service", "orders-service");
        additionalInfo.put("issued_at", System.currentTimeMillis());
        additionalInfo.put("client_id", authentication.getOAuth2Request().getClientId());
        
        // Add user information if available
        if (authentication.getUserAuthentication() != null) {
            additionalInfo.put("user_id", authentication.getUserAuthentication().getName());
            additionalInfo.put("user_authorities", authentication.getUserAuthentication().getAuthorities());
        }
        
        accessToken.getAdditionalInformation().putAll(additionalInfo);
        
        return accessToken;
    }
}
```

## 6. Client Configuration Examples

### 6.1 Web Client Configuration
```java
// WebClientConfig.java
package com.globalbooks.orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.security.oauth2.client.OAuth2RestTemplate;
import org.springframework.security.oauth2.client.token.grant.client.ClientCredentialsResourceDetails;
import java.util.Arrays;

@Configuration
public class WebClientConfig {
    
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
    
    @Bean
    public OAuth2RestTemplate oauth2RestTemplate() {
        ClientCredentialsResourceDetails resourceDetails = new ClientCredentialsResourceDetails();
        resourceDetails.setClientId("web-client");
        resourceDetails.setClientSecret("web-secret");
        resourceDetails.setAccessTokenUri("http://localhost:8081/oauth2/token");
        resourceDetails.setScope(Arrays.asList("read", "write"));
        
        return new OAuth2RestTemplate(resourceDetails);
    }
}
```

### 6.2 API Client Configuration
```java
// ApiClientConfig.java
package com.globalbooks.orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.OAuth2RestTemplate;
import org.springframework.security.oauth2.client.token.grant.client.ClientCredentialsResourceDetails;
import java.util.Arrays;

@Configuration
public class ApiClientConfig {
    
    @Bean
    public OAuth2RestTemplate apiRestTemplate() {
        ClientCredentialsResourceDetails resourceDetails = new ClientCredentialsResourceDetails();
        resourceDetails.setClientId("api-client");
        resourceDetails.setClientSecret("api-secret");
        resourceDetails.setAccessTokenUri("http://localhost:8081/oauth2/token");
        resourceDetails.setScope(Arrays.asList("read", "write"));
        
        return new OAuth2RestTemplate(resourceDetails);
    }
}
```

## 7. OAuth2 Client Examples

### 7.1 Client Credentials Flow
```java
// ClientCredentialsExample.java
package com.globalbooks.orders.client;

import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.HashMap;

@Component
public class ClientCredentialsExample {
    
    @Autowired
    private RestTemplate restTemplate;
    
    public String getAccessToken() {
        String tokenUrl = "http://localhost:8081/oauth2/token";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("api-client", "api-secret");
        headers.set("Content-Type", "application/x-www-form-urlencoded");
        
        String body = "grant_type=client_credentials&scope=read write";
        
        HttpEntity<String> request = new HttpEntity<>(body, headers);
        
        ResponseEntity<Map> response = restTemplate.exchange(
            tokenUrl, HttpMethod.POST, request, Map.class);
        
        Map<String, Object> tokenResponse = response.getBody();
        return (String) tokenResponse.get("access_token");
    }
    
    public ResponseEntity<String> callOrdersApi(String accessToken) {
        String apiUrl = "http://localhost:8081/orders-service/orders";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        return restTemplate.exchange(
            apiUrl, HttpMethod.GET, request, String.class);
    }
}
```

### 7.2 Password Flow
```java
// PasswordFlowExample.java
package com.globalbooks.orders.client;

import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.HashMap;

@Component
public class PasswordFlowExample {
    
    @Autowired
    private RestTemplate restTemplate;
    
    public String getAccessToken(String username, String password) {
        String tokenUrl = "http://localhost:8081/oauth2/token";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("web-client", "web-secret");
        headers.set("Content-Type", "application/x-www-form-urlencoded");
        
        String body = String.format(
            "grant_type=password&username=%s&password=%s&scope=read write",
            username, password);
        
        HttpEntity<String> request = new HttpEntity<>(body, headers);
        
        ResponseEntity<Map> response = restTemplate.exchange(
            tokenUrl, HttpMethod.POST, request, Map.class);
        
        Map<String, Object> tokenResponse = response.getBody();
        return (String) tokenResponse.get("access_token");
    }
    
    public ResponseEntity<String> callOrdersApi(String accessToken) {
        String apiUrl = "http://localhost:8081/orders-service/orders";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        return restTemplate.exchange(
            apiUrl, HttpMethod.GET, request, String.class);
    }
}
```

## 8. Application Properties

### 8.1 OAuth2 Configuration
```properties
# application.properties
# OAuth2 Configuration
oauth2.client.id=orders-service
oauth2.client.secret=orders-secret
oauth2.client.scope=read,write
oauth2.client.access-token-validity=3600
oauth2.client.refresh-token-validity=86400

# JWT Configuration
oauth2.jwt.signing-key=globalbooks-secret-key-2024-very-long-and-secure
oauth2.jwt.access-token-validity=3600
oauth2.jwt.refresh-token-validity=86400

# Client Configuration
oauth2.client.web.id=web-client
oauth2.client.web.secret=web-secret
oauth2.client.api.id=api-client
oauth2.client.api.secret=api-secret
oauth2.client.admin.id=admin-client
oauth2.client.admin.secret=admin-secret

# Security Configuration
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8081
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8081/.well-known/jwks.json
```

## 9. Testing OAuth2 Setup

### 9.1 Postman Collection
```json
{
  "info": {
    "name": "OrdersService OAuth2 Tests",
    "description": "Test OAuth2 authentication and API access"
  },
  "item": [
    {
      "name": "Get Access Token - Client Credentials",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/x-www-form-urlencoded"
          }
        ],
        "body": {
          "mode": "urlencoded",
          "urlencoded": [
            {
              "key": "grant_type",
              "value": "client_credentials"
            },
            {
              "key": "scope",
              "value": "read write"
            }
          ]
        },
        "url": {
          "raw": "http://localhost:8081/oauth2/token",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8081",
          "path": ["oauth2", "token"]
        },
        "auth": {
          "type": "basic",
          "basic": [
            {
              "key": "username",
              "value": "api-client"
            },
            {
              "key": "password",
              "value": "api-secret"
            }
          ]
        }
      }
    },
    {
      "name": "Get Orders with Token",
      "request": {
        "method": "GET",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{access_token}}"
          }
        ],
        "url": {
          "raw": "http://localhost:8081/orders-service/orders",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8081",
          "path": ["orders-service", "orders"]
        }
      }
    }
  ]
}
```

## 10. Key Benefits

### 10.1 Security Features
- **Token-based Authentication**: Secure API access without sharing credentials
- **Scope-based Authorization**: Granular permission control
- **Stateless Sessions**: No server-side session storage
- **JWT Tokens**: Self-contained, verifiable tokens

### 10.2 Integration Benefits
- **Standard Protocol**: Widely supported OAuth2 standard
- **Multiple Client Types**: Support for various client applications
- **Token Refresh**: Automatic token renewal
- **Centralized Security**: Unified authentication across services

### 10.3 Compliance
- **OAuth2 Standard**: RFC 6749 compliance
- **JWT Standard**: RFC 7519 compliance
- **Industry Best Practices**: Follows security best practices
- **Audit Trail**: Comprehensive security logging 