package com.example.attempt_service.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.example.attempt_service.dto.AnswerRequest;
import com.example.attempt_service.dto.AttemptResponse;
import com.example.attempt_service.dto.ReviewResponse;
import com.example.attempt_service.dto.SubmitResponse;
import com.example.attempt_service.service.AttemptService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/attempts")
public class AttemptController {
	
	@Autowired
	private AttemptService attemptService;
	
	private boolean isAdmin(HttpServletRequest request) {
	    String roles = request.getHeader("X-Roles");
	    return roles != null && roles.contains("ROLE_ADMIN");
	}
	
	@PreAuthorize("hasRole('USER')")
	@PostMapping("/start/{quizId}")
	public ResponseEntity<AttemptResponse> startAttempt(@PathVariable int quizId, HttpServletRequest request){
		int userId = Integer.parseInt(request.getHeader("X-User-Id"));
		return new ResponseEntity<>(attemptService.startAttempt(quizId, userId), HttpStatus.CREATED);
	}
	
	@PreAuthorize("hasRole('USER')")
	@PostMapping("/{attemptId}/answer")
	public ResponseEntity<Void> saveAnswer(
	        @PathVariable String attemptId,
	        @RequestBody AnswerRequest request
	        ) {
	    attemptService.saveAnswer(attemptId, request);
	    return ResponseEntity.ok().build();
	}
	
	@PreAuthorize("hasRole('USER')")
	@PutMapping("/submit/{quizId}")
	public ResponseEntity<SubmitResponse> submitAttempt(@PathVariable int quizId, HttpServletRequest request){
		int userId = Integer.parseInt(request.getHeader("X-User-Id"));
		return new ResponseEntity<>(attemptService.submitAttempt(quizId, userId), HttpStatus.CREATED);
	}
	
	// GET /attempts/history
    // Returns all completed attempts for the logged-in user
	@PreAuthorize("hasRole('USER')")
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<AttemptResponse>> getHistory(@PathVariable int userId, HttpServletRequest request){
		 int currentUserId = Integer.parseInt(request.getHeader("X-User-Id"));

		 boolean admin = isAdmin(request);

		 // USER can only access their own data
		 if (!admin && currentUserId != userId) {
		     throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
		 }
        return new ResponseEntity<>(attemptService.getHistory(userId), HttpStatus.OK);
    }
    
	@PreAuthorize("hasRole('USER')")
    @GetMapping("/{attemptId}/review")
    public ResponseEntity<List<ReviewResponse>> reviewAttempt(
    		@PathVariable String attemptId, HttpServletRequest request) {
		int userId = Integer.parseInt(request.getHeader("X-User-Id"));
        return new ResponseEntity<>(attemptService.reviewAttempt(userId, attemptId), HttpStatus.OK);
    }
    
    
}
