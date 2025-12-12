package com.project.shopapp.filters;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.project.shopapp.components.JwtTokenUtil;
import com.project.shopapp.models.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor

public class JwtTokenFilter extends OncePerRequestFilter{

    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;
    
    @Value("${api.prefix}")
    private String apiPrefix;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        try {
        if(isBypassToken(request)) {
            filterChain.doFilter(request, response); //enable bypass
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        if( authHeader == null || !authHeader.startsWith("Bearer ")){
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        final String token = authHeader.substring(7);
        final String phoneNumber = jwtTokenUtil.extractPhoneNumber(token);

        if(phoneNumber != null && SecurityContextHolder.getContext().getAuthentication() == null){
            User userDetails = (User) userDetailsService.loadUserByUsername(phoneNumber);
            if(jwtTokenUtil.validateToken(token, userDetails)){
                UsernamePasswordAuthenticationToken authenticationToken = 
                            new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                            );
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
            filterChain.doFilter(request, response); //enable bypass
        }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
        }

    }

    private boolean isBypassToken(@NonNull  HttpServletRequest request) {
        final List<Pair<String, String>> bypassTokens = Arrays.asList(
                Pair.of(String.format("%s/products", apiPrefix), "GET"),
                Pair.of(String.format("%s/categories", apiPrefix), "GET"),
                Pair.of(String.format("%s/users/register", apiPrefix), "POST"),
                Pair.of(String.format("%s/users/login", apiPrefix), "POST")
        );
        for(Pair<String, String> bypassToken: bypassTokens) {
            if (request.getServletPath().contains(bypassToken.getFirst()) &&
                    request.getMethod().equals(bypassToken.getSecond())) {
                return true;
            }
        }
        return false;
    }
    
}

// xem tai lieu:   https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
/*

    1. Filter
    BearerTokenAuthenticationFilter → tạo BearerTokenAuthenticationToken → gửi vào AuthenticationManager.

    2. AuthenticationManager
    ProviderManager chọn JwtAuthenticationProvider.

    3. JwtAuthenticationProvider
    Dùng JwtDecoder để:
    decode
    verify
    validate (exp,…)

    4. JwtAuthenticationProvider
    Dùng JwtAuthenticationConverter để chuyển JWT → authorities.

    5. Kết quả Authentication
    Trả về JwtAuthenticationToken (authenticated)
    → SecurityContextHolder.setAuthentication(jwtAuthToken).

*/