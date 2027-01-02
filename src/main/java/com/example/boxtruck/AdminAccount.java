package com.example.boxtruck;

import java.time.Duration;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;

// The one admin login, and the cookie that keeps you logged in.
@Configuration
public class AdminAccount {

    private static final Logger log = LoggerFactory.getLogger(AdminAccount.class);

    private final String username;
    private final String password;

    public AdminAccount(
            @Value("${spring.security.user.name:admin}") String username,
            @Value("${spring.security.user.password:}") String password) {
        this.username = username;
        if (password.isBlank()) {
            this.password = UUID.randomUUID().toString();
            log.warn("No admin password is set. Using this one until the server restarts: {}", this.password);
        } else {
            this.password = password;
        }
    }

    @Bean
    public UserDetailsService users() {
        return name -> {
            if (!name.equals(username)) {
                throw new UsernameNotFoundException("No such user");
            }
            // {noop} means the password is compared as is. It lives in the server's settings, not a database.
            return User.withUsername(username).password("{noop}" + password).build();
        };
    }

    // After a login, the browser gets a signed cookie that works for 14 days.
    // It holds a signature, not the password, and changing the password cancels it.
    @Bean
    public TokenBasedRememberMeServices staySignedIn(UserDetailsService users) {
        TokenBasedRememberMeServices services =
                new TokenBasedRememberMeServices("goldrunner-admin:" + password, users);
        services.setCookieName("admin-login");
        services.setAlwaysRemember(true);
        services.setTokenValiditySeconds((int) Duration.ofDays(14).toSeconds());
        // Strict: the browser never sends this cookie with requests from other websites.
        services.setCookieCustomizer(cookie -> cookie.setAttribute("SameSite", "Strict"));
        return services;
    }
}
