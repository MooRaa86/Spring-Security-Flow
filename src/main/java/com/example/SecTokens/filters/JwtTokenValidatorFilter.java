package com.example.SecTokens.filters;

import com.example.SecTokens.service.jwtService;
import com.example.SecTokens.utils.Constants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtTokenValidatorFilter extends OncePerRequestFilter {

    private final jwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader(Constants.JWT_HEADER);
        if(token == null || token.isBlank() || !token.startsWith("Bearer ")){
            filterChain.doFilter(request, response);
            return;
        }
        String accessToken = token.substring(7);
        try {
            jwtService.validateToken(accessToken);
        } catch (Exception ex) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("""
                    {
                      "error": "Invalid JWT token"
                    }
                    """);
            return;
        }

        filterChain.doFilter(request, response);

    }
}
