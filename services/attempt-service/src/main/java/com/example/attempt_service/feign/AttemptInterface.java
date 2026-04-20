package com.example.attempt_service.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.attempt_service.dto.QuestionWrapper;
import com.example.attempt_service.dto.Response;
import com.example.attempt_service.dto.ResultResponse;


@FeignClient("QUESTION-SERVICE")
public interface AttemptInterface {
	
	// getScore
	@PostMapping("question/getScore")
	public ResponseEntity<Integer> getScore(@RequestBody List<Response> responses);
	
	@PostMapping("question/evaluate")
	public ResponseEntity<ResultResponse> evaluate(
	        @RequestBody List<Response> responses);
	
	@PostMapping("question/getQuestions")
	public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(@RequestBody List<Integer> questionIds);
}
