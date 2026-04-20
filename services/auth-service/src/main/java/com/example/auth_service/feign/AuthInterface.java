package com.example.auth_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.auth_service.model.User;

@FeignClient("USER-SERVICE")
public interface AuthInterface {

	@GetMapping("users/{userId}")
	public ResponseEntity<User> getUserById(@PathVariable int userId);
	
	@PostMapping("/users")
	public ResponseEntity<User> createUser(@RequestBody User user);

	@GetMapping("/users/lookup")
	public ResponseEntity<User> getUserByEmail(@RequestParam("email") String email);
}
