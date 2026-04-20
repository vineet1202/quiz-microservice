package com.example.auth_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.auth_service.feign.AuthInterface;
import com.example.auth_service.model.User;
import com.example.auth_service.service.JwtService;

@Controller
@RequestMapping("auth")
public class AuthController {
	
	@Autowired
	private AuthInterface authInterface;
	
	@Autowired
	AuthenticationManager authenticationManager;
	
	@Autowired
	private JwtService jwtService;
	
	@PostMapping("register")
	public ResponseEntity<User> register(@RequestBody User user) {
	  return new ResponseEntity<>(authInterface.createUser(user).getBody(), HttpStatus.CREATED);
	}
	
	@PostMapping("login")
	public ResponseEntity<String> login(@RequestBody User user){
		
		authenticationManager
		.authenticate(
				new UsernamePasswordAuthenticationToken(
						user.getEmail(), user.getPassword()
				));
		
		String token = jwtService.generateToken(user);
//		String token = jwtService.generateToken(user.getEmail());

		return new ResponseEntity<>(token, HttpStatus.OK);
	}
}
