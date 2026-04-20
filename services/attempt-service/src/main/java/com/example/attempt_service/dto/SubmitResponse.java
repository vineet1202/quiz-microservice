package com.example.attempt_service.dto;

public class SubmitResponse {
	 private String attemptId;
	 private Integer score;
	 private Integer totalQuestions;
	 private Integer correctAnswers;
	 private String completedAt;
	 
	 public SubmitResponse() {
		super();
	}
	 public String getAttemptId() {
		 return attemptId;
	 }
	 public void setAttemptId(String attemptId) {
		 this.attemptId = attemptId;
	 }
	 public Integer getScore() {
		 return score;
	 }
	 public void setScore(Integer score) {
		 this.score = score;
	 }
	 public Integer getTotalQuestions() {
		 return totalQuestions;
	 }
	 public void setTotalQuestions(Integer totalQuestions) {
		 this.totalQuestions = totalQuestions;
	 }
	 public Integer getCorrectAnswers() {
		 return correctAnswers;
	 }
	 public void setCorrectAnswers(Integer correctAnswers) {
		 this.correctAnswers = correctAnswers;
	 }
	 public String getCompletedAt() {
		 return completedAt;
	 }
	 public void setCompletedAt(String completedAt) {
		 this.completedAt = completedAt;
	 }
	 
	 
}
