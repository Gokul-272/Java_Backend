package com.practice.employee_management.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        String message = "Unauthorized access. Please login or provide a valid JWT token.";
        String error = authException != null ? authException.getMessage() : "N/A";
        String path = request.getServletPath();

        // Escape double quotes to ensure valid JSON output
        String safeError = error.replace("\"", "\\\"");
        String safePath = path.replace("\"", "\\\"");

        String json = String.format(
                "{\"success\":false,\"message\":\"%s\",\"error\":\"%s\",\"path\":\"%s\"}",
                message, safeError, safePath
        );

        response.getWriter().write(json);
    }
}
