package com.example.question_service.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.question_service.dao.QuestionDao;
import com.example.question_service.model.Question;
import com.example.question_service.model.QuestionWrapper;
import com.example.question_service.model.Response;
import com.example.question_service.model.ResultResponse;

@Service
public class QuestionService {
	
	@Autowired
	QuestionDao questionDao;
	
	public ResponseEntity<List<Question>> getAllQuestions(){
		try {
			return new ResponseEntity<>(questionDao.findAll(), HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace(); 
		}
		return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST );
	}
	
	public ResponseEntity<List<Question>> getQuestionsByCategory(String category){
		try {
			return new ResponseEntity<>(questionDao.findByCategoryIgnoreCase(category), HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
	}

	public ResponseEntity<String> addQuestion(Question question) {
		try {
			questionDao.save(question);
			return new ResponseEntity<>("Success", HttpStatus.CREATED);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
		return new ResponseEntity<>("Error adding question", HttpStatus.BAD_REQUEST);
		
	}

	public ResponseEntity<String> deleteQuestion(Question question) {
		try {
			questionDao.delete(question);
			return new ResponseEntity<>("Success", HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
		return new ResponseEntity<>("Error deleting question", HttpStatus.BAD_REQUEST);
	}

	public ResponseEntity<List<Integer>> getQuestionsForQuiz(String categoryName, Integer num) {
		List<Integer> questionIds = questionDao.findRandomQuestionsByCategory(categoryName, num); 
		return new ResponseEntity<>(questionIds, HttpStatus.OK);
	}
	
	public ResponseEntity<List<QuestionWrapper>> getQuestionsFromId(List<Integer> questionIds){
		List<QuestionWrapper> questions = new ArrayList<>();
		
		for(Integer id : questionIds) {
			Question q = questionDao.findById(id).get();
			QuestionWrapper qw = new QuestionWrapper(q.getId(), q.getQuestionTitle(), q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4());
			questions.add(qw);
		}
		
		return new ResponseEntity<>(questions, HttpStatus.OK);
	}

	public ResponseEntity<Integer> getScore(List<Response> responses) {
		
		int right = 0;
		for(Response response : responses) {
			Question q = questionDao.findById(response.getId()).get();
			if(response.getResponse().equals(q.getRightAnswer())) {
				right++;
			}
		}
		
		return new ResponseEntity<>(right, HttpStatus.OK);
		
	}

	public ResponseEntity<ResultResponse> evaluate(List<Response> responses) {
		 // 1. Extract all question IDs from incoming responses
	    List<Integer> questionIds = responses.stream()
	            .map(Response::getId)
	            .toList();
	    
	    // 2. Fetch all corresponding questions from DB in a single call
	    List<Question> questions = questionDao.findAllById(questionIds);
	    
	    // 3. Create a map for O(1) lookup → questionId -> Question
	    Map<Integer, Question> questionMap = new HashMap<>();
	    for (Question q : questions) {
	        questionMap.put(q.getId(), q);
	    }
	    
	    // 4. Initialize result variables
	    int score = 0;
	    int correctAnswers = 0;
	    
	    // Stores per-question correctness → questionId -> true/false
	    Map<Integer, Boolean> resultMap = new HashMap<>();
	    
	    // 5. Iterate over each user response and evaluate
	    for (Response res : responses) {

	        // Fetch corresponding question
	        Question question = questionMap.get(res.getId());

	        // Safety check: skip if question not found
	        if (question == null) continue;

	        // Normalize strings to avoid mismatch due to spaces/case
	        String userAnswer = res.getResponse().trim();
	        String correctAnswer = question.getRightAnswer().trim();

	        // Compare user answer with correct answer (case-insensitive)
	        boolean isCorrect = correctAnswer.equalsIgnoreCase(userAnswer);

	        // Store result for this question
	        resultMap.put(res.getId(), isCorrect);

	        // Update score and correct count
	        if (isCorrect) {
	            score++;              // assuming +1 per correct answer
	            correctAnswers++;
	        }
	    }

	    // 6. Build and return final result response
	    ResultResponse result = new ResultResponse();
	    result.setScore(score);
	    result.setCorrectAnswers(correctAnswers);
	    result.setResultMap(resultMap);

	    return new ResponseEntity<>(result, HttpStatus.OK);
		
	}
	
	 
}
