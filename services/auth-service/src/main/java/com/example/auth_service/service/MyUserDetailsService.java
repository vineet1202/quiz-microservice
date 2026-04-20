package com.example.auth_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.auth_service.feign.AuthInterface;
import com.example.auth_service.model.User;
import com.example.auth_service.model.UserPrincipal;

@Service
public class MyUserDetailsService implements UserDetailsService {

	@Autowired
	private AuthInterface authInterface;
	
	private static final Logger log = LoggerFactory.getLogger(MyUserDetailsService.class);
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		//username is email
		log.debug("Attempting to load user by email: {}", email);

		User user= authInterface.getUserByEmail(email).getBody();
		
		if (user==null) {
			log.warn("User not found for email: {}", email);
			throw new UsernameNotFoundException("User 404");
		}
		
		log.debug("User found: {}", user.getEmail());
		return new UserPrincipal(user);
	}

}