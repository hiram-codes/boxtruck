package com.example.boxtruck;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        HttpStatusEntryPoint unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

        http
            // What customers can do without logging in. Everything else needs a login.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/quotes").permitAll()
                .requestMatchers(HttpMethod.GET, "/hello", "/services").permitAll()
                // The website's own files. /admin is only the login page, not the quotes.
                .requestMatchers(HttpMethod.GET, "/", "/index.html", "/admin", "/assets/**").permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated())
            // The admin page sends the username and password with each request.
            .httpBasic(basic -> basic.authenticationEntryPoint(unauthorized))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorized))
            // No login cookie is used, so CSRF (an attack on cookies) doesn't apply.
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
