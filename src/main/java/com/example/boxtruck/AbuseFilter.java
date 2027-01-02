package com.example.boxtruck;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

// Runs before the login check. Slows down spam and password guessing.
public class AbuseFilter extends OncePerRequestFilter {

    private final AttemptLimiter quotes;
    private final AttemptLimiter failedLogins;

    public AbuseFilter(AttemptLimiter quotes, AttemptLimiter failedLogins) {
        this.quotes = quotes;
        this.failedLogins = failedLogins;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String visitor = request.getRemoteAddr();
        boolean loggingIn = request.getHeader(HttpHeaders.AUTHORIZATION) != null;
        boolean sendingQuote = request.getMethod().equals("POST") && request.getRequestURI().equals("/quotes");

        if (loggingIn && failedLogins.isBlocked(visitor)) {
            tooMany(response);
            return;
        }
        if (sendingQuote && !quotes.tryAttempt(visitor)) {
            tooMany(response);
            return;
        }

        chain.doFilter(request, response);

        if (loggingIn && response.getStatus() == HttpStatus.UNAUTHORIZED.value()) {
            failedLogins.tryAttempt(visitor);
        }
    }

    private void tooMany(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"Too many tries. Please wait a few minutes.\"}");
    }
}
