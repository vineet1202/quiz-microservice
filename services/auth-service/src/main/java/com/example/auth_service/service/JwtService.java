package com.example.auth_service.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.example.auth_service.model.User;
import com.example.auth_service.model.UserPrincipal;
import com.quizapp.common.security.JwtUtil;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Service
public class JwtService {
	
	private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtService(@Value("${jwt.secret}") String secretKey,
                      UserDetailsService userDetailsService) {
        this.jwtUtil = new JwtUtil(secretKey);
        this.userDetailsService = userDetailsService;
    }

    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());  //remember username is email
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        
        UserPrincipal userPrincipal = (UserPrincipal) userDetailsService.loadUserByUsername(user.getEmail());
        claims.put("role", role);
        claims.put("userId", userPrincipal.getUser().getId());
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getEmail())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 30))
                .signWith(jwtUtil.getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // delegate everything else to JwtUtil
    public String extractUserName(String token) {
        return jwtUtil.extractUserName(token);
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        return jwtUtil.validateToken(token, userDetails.getUsername());
    }

}
