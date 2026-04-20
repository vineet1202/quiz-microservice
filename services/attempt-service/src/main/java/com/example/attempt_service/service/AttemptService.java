package com.example.attempt_service.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.attempt_service.dao.AttemptAnswerDao;
import com.example.attempt_service.dao.AttemptDao;
import com.example.attempt_service.dto.AnswerRequest;
import com.example.attempt_service.dto.AttemptResponse;
import com.example.attempt_service.dto.QuestionWrapper;
import com.example.attempt_service.dto.Response;
import com.example.attempt_service.dto.ResultResponse;
import com.example.attempt_service.dto.ReviewResponse;
import com.example.attempt_service.dto.SubmitResponse;
import com.example.attempt_service.feign.AttemptInterface;
import com.example.attempt_service.model.AttemptAnswers;
import com.example.attempt_service.model.Attempts;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AttemptService {
	
	@Autowired
	private AttemptDao attemptDao;
	
	@Autowired
	private AttemptAnswerDao answerDao;
	
	@Autowired
	private AttemptInterface attemptInterface;
	
	private AttemptResponse mapToResponse(Attempts attempts) {
		AttemptResponse res = new AttemptResponse();
		
		res.setAttemptId(attempts.getAttemptId());
		res.setQuizId(attempts.getQuizId());
		res.setUserId(attempts.getUserId());
		res.setStartedAt(attempts.getStartedAt());
		res.setStatus(attempts.getStatus());
		res.setScore(attempts.getScore());	
		res.setCompletedAt(attempts.getCompletedAt());
		return res;
	}

	public AttemptResponse startAttempt(int quizId, int userId) {
		
		Attempts res = new Attempts();
		res.setQuizId(quizId);
		res.setStatus("IN_PROGRESS");
		res.setStartedAt(LocalDateTime.now());
		res.setUserId(userId);	
		
		attemptDao.save(res);

		return mapToResponse(res);
		
	}
	
	public void saveAnswer(String attemptId, AnswerRequest request) {
		AttemptAnswers ans = answerDao
		        .findByAttemptIdAndQuestionId(attemptId, request.getQuestionId())
		        .orElse(new AttemptAnswers());

		    ans.setAttemptId(Integer.parseInt(attemptId));
		    ans.setQuestionId(request.getQuestionId());
		    ans.setResponse(request.getResponse());

		    answerDao.save(ans);
	}

	public SubmitResponse submitAttempt(int quizId, int userId) {
		
		 // 1. Get latest active attempt
	    Attempts attempt = attemptDao
	            .findTopByUserIdAndQuizIdOrderByStartedAtDesc(userId, quizId);

	    if (attempt == null || attempt.getStatus().equals("COMPLETED")) {
	        throw new RuntimeException("Invalid attempt");
	    }
	    
	    // 2. Get saved answers
	    List<AttemptAnswers> answers = answerDao.findByAttemptId(attempt.getAttemptId());

	    // 3. Convert to Question Service format
	    List<Response> responses = new ArrayList<>();
	    for (AttemptAnswers ans : answers) {
	        responses.add(new Response(ans.getQuestionId(), ans.getResponse()));
	    }
	    
	    ResultResponse result = attemptInterface.evaluate(responses).getBody();
	    
	    if (result == null) {
	        throw new RuntimeException("Evaluation failed");
	    }

	    int score = result.getScore();
	    int correctAnswers = result.getCorrectAnswers();
	    Map<Integer, Boolean> resultMap = result.getResultMap();
	    
	    // 5. Set isCorrect for each answer
	    for (AttemptAnswers ans : answers) {

	        Boolean isCorrect = resultMap.get(ans.getQuestionId());

	        // Safety check (in case missing)
	        if (isCorrect != null) {
	            ans.setCorrect(isCorrect);
	        } else {
	            ans.setCorrect(false);
	        }
	    }

	    // persist updated answers
	    answerDao.saveAll(answers);

	    // 6. Update attempt
	    attempt.setScore(score);
	    attempt.setStatus("COMPLETED");
	    attempt.setCompletedAt(LocalDateTime.now());

	    attemptDao.save(attempt);

	    // 7. Build response
	    SubmitResponse res = new SubmitResponse();
	    res.setAttemptId(String.valueOf(attempt.getAttemptId()));
	    res.setScore(score);
	    res.setTotalQuestions(answers.size());
	    res.setCorrectAnswers(correctAnswers);
	    res.setCompletedAt(attempt.getCompletedAt().toString());

	    return res;
	    
	    
	}

	public List<AttemptResponse> getHistory(int userId) {
		
		List<Attempts> list = attemptDao.findByUserIdAndStatus(userId, "COMPLETED");
		
		List<AttemptResponse> res = new ArrayList<>();
		
		for(Attempts it : list) {
			AttemptResponse response = mapToResponse(it);
			res.add(response);
		}
		
		return res;
	}

	public List<ReviewResponse> reviewAttempt(int userId, String attemptId) {
		 List<AttemptAnswers> answers =
		            answerDao.findByAttemptId(Integer.parseInt(attemptId));

		    List<Integer> questionIds = answers.stream()
		            .map(AttemptAnswers::getQuestionId)
		            .toList();

		    // Fetch question details from Question Service
		    
		    List<QuestionWrapper> questions = attemptInterface.getQuestionsFromId(questionIds).getBody();

		    Map<Integer, QuestionWrapper> questionMap = new HashMap<>();
		    for (QuestionWrapper q : questions) {
		        questionMap.put(q.getId(), q);
		    }

		    List<ReviewResponse> reviewList = new ArrayList<>();

		    for (AttemptAnswers ans : answers) {

		        QuestionWrapper q = questionMap.get(ans.getQuestionId());

		        ReviewResponse review = new ReviewResponse();

		        review.setQuestionId(ans.getQuestionId());
		        review.setQuestionTitle(q.getQuestionTitle());          // ✅ add this
		        List<String> options = Arrays.asList(
		                q.getOption1(),
		                q.getOption2(),
		                q.getOption3(),
		                q.getOption4()
		        );

		        review.setOptions(options);             // ✅ add this
		        review.setUserResponse(ans.getResponse());
		        review.setCorrect(ans.isCorrect());

		        reviewList.add(review);
		    }

		    return reviewList;

	}
	
}
