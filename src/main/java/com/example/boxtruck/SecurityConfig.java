package com.example.boxtruck;

import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            TokenBasedRememberMeServices staySignedIn,
            @Value("${app.max-quotes-per-10-minutes:5}") int maxQuotes,
            @Value("${app.max-failed-logins-per-15-minutes:10}") int maxFailedLogins) throws Exception {

        HttpStatusEntryPoint unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        AbuseFilter abuseFilter = new AbuseFilter(
                new AttemptLimiter(maxQuotes, Duration.ofMinutes(10), Clock.systemUTC()),
                new AttemptLimiter(maxFailedLogins, Duration.ofMinutes(15), Clock.systemUTC()));

        http
            // What customers can do without logging in. Everything else needs a login.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/quotes").permitAll()
                .requestMatchers(HttpMethod.GET, "/hello", "/services").permitAll()
                // The website's own files. /admin is only the login page, not the quotes.
                .requestMatchers(HttpMethod.GET, "/", "/index.html", "/admin", "/privacy", "/assets/**",
                        "/favicon.png", "/apple-touch-icon.png", "/share.png", "/robots.txt").permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated())
            // The admin page sends the username and password once. After that, a cookie
            // keeps you logged in (see AdminAccount).
            .httpBasic(basic -> basic.authenticationEntryPoint(unauthorized))
            .rememberMe(remember -> remember.rememberMeServices(staySignedIn).key(staySignedIn.getKey()))
            .logout(logout -> logout.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorized))
            .addFilterBefore(abuseFilter, BasicAuthenticationFilter.class)
            // CSRF is when another website uses your login cookie behind your back. Ours is
            // marked SameSite=Strict, so browsers never send it from other websites.
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            // Tells browsers to only run code and styles that come from this site.
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; "
                        + "font-src 'self' data:; object-src 'none'; base-uri 'self'; "
                        + "form-action 'self'; frame-ancestors 'none'"))
                .referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)));

        return http.build();
    }
}
