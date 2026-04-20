package com.example.attempt_service.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.attempt_service.model.AttemptAnswers;

public interface AttemptAnswerDao extends JpaRepository<AttemptAnswers, Integer>{

	List<AttemptAnswers> findByAttemptId(int id);

	Optional<AttemptAnswers> findByAttemptIdAndQuestionId(String attemptId, int questionId);

}
