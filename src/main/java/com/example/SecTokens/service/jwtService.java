package com.example.SecTokens.service;

import com.example.SecTokens.entities.UserEntity;
import com.example.SecTokens.repository.UserRepository;
import com.example.SecTokens.utils.Constants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class jwtService {

    private final UserRepository userRepository;
    private long accessTokenExpiration = Constants.JWT_ACCESS_TOKEN_EXPIRATION;
    private long refreshTokenExpiration = Constants.JWT_REFRESH_TOKEN_EXPIRATION;

    @Value("${application.jwt.secret}")
    private String JWT_SECRET_DEFAULT_VALUE;

    public String generateAccessToken(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new UsernameNotFoundException("No authentication found in SecurityContext");
        }

        SecretKey secretKey = getSecretKey();

        String username = authentication.getName();
        String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        UserEntity user = userRepository.findByEmail(username).orElseThrow(()
                -> new UsernameNotFoundException("User not found for this email : " + username));

        return Jwts.builder()
                .issuer("Omar Medhat")
                .subject("ACCESS Token")
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + accessTokenExpiration))
                .claim("email", username)
                .claim("userName", user.getUserName())
                .claim("authorities", authorities)
                .signWith(secretKey)
                .compact();
    }

    public String generateRefreshToken(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new UsernameNotFoundException("No authentication found in SecurityContext");
        }

        SecretKey secretKey = getSecretKey();

        String username = authentication.getName();
        String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        UserEntity user = userRepository.findByEmail(username).orElseThrow(()
                -> new UsernameNotFoundException("User not found for this email : " + username));

        return Jwts.builder()
                .issuer("Omar Medhat")
                .subject("REFRESH Token")
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + refreshTokenExpiration))
                .claim("email", username)
                .claim("userName", user.getUserName())
                .claim("authorities", authorities)
                .signWith(secretKey)
                .compact();
    }

    public void validateToken(String token){
        SecretKey secretKey = getSecretKey();
        Claims claims = Jwts.parser().verifyWith(secretKey)
                .build().parseSignedClaims(token).getPayload();
        String username = String.valueOf(claims.get("email"));
        String authorities = String.valueOf(claims.get("authorities"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(username,null,
                AuthorityUtils.commaSeparatedStringToAuthorityList(authorities));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    public boolean isTokenValid(String Token) {

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(Token)
                    .getPayload();

            Date expiration = claims.getExpiration();

            return expiration.after(new Date());

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Claims extractClaims(String token){
        SecretKey secretKey = getSecretKey();
        return Jwts.parser().verifyWith(secretKey)
                .build().parseSignedClaims(token).getPayload();
    }

    public SecretKey getSecretKey() {
        String secret = JWT_SECRET_DEFAULT_VALUE;
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }


}
