package com.example.question_service.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.quizapp.common.security.JwtUtil;

import io.jsonwebtoken.Jwts;

@Service
public class JwtService {
	
	private final JwtUtil jwtUtil;
	
	public JwtService(@Value("${jwt.secret}") String secretKey) {
		this.jwtUtil = new JwtUtil(secretKey);
	}

    // delegate everything else to JwtUtil
    public String extractUserName(String token) {
        return jwtUtil.extractUserName(token);
    }

    public boolean validateToken(String token) {
    	 try {
             Jwts.parserBuilder()
                 .setSigningKey(jwtUtil.getKey())
                 .build()
                 .parseClaimsJws(token);
             return true;
         } catch (Exception e) {
             return false;
         }
    }
}
