package com.example.attempt_service.dto;

import java.time.LocalDateTime;

public class AttemptResponse{
	
	private int attemptId;
	private int userId;
	private int quizId;
	private String status;
	private LocalDateTime startedAt;
	private int score;
	private LocalDateTime completedAt;
	
	public AttemptResponse() {
		super();
	}
	public AttemptResponse(int id, int userId, int quizId, String status, LocalDateTime startedAt, int score,
			LocalDateTime completedAt) {
		super();
		this.attemptId = id;
		this.userId = userId;
		this.quizId = quizId;
		this.status = status;
		this.startedAt = startedAt;
		this.score = score;
		this.completedAt = completedAt;
	}
	public int getAttemptId() {
		return attemptId;
	}
	public void setAttemptId(int attemptId) {
		this.attemptId = attemptId;
	}
	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	}
	public int getQuizId() {
		return quizId;
	}
	public void setQuizId(int quizId) {
		this.quizId = quizId;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public LocalDateTime getStartedAt() {
		return startedAt;
	}
	public void setStartedAt(LocalDateTime startedAt) {
		this.startedAt = startedAt;
	}
	public int getScore() {
		return score;
	}
	public void setScore(int score) {
		this.score = score;
	}
	public LocalDateTime getCompletedAt() {
		return completedAt;
	}
	public void setCompletedAt(LocalDateTime completedAt) {
		this.completedAt = completedAt;
	}
	
	
}