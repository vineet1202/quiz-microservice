package com.example.question_service.model;

import java.util.Map;

public class ResultResponse {
	private int score;
	private int correctAnswers;
	private Map<Integer, Boolean> resultMap;
	
	public int getScore() {
		return score;
	}
	public void setScore(int score) {
		this.score = score;
	}
	public int getCorrectAnswers() {
		return correctAnswers;
	}
	public void setCorrectAnswers(int correctAnswers) {
		this.correctAnswers = correctAnswers;
	}
	public Map<Integer, Boolean> getResultMap() {
		return resultMap;
	}
	public void setResultMap(Map<Integer, Boolean> resultMap) {
		this.resultMap = resultMap;
	}
	
}
