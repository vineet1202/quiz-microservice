package com.example.attempt_service.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.attempt_service.model.Attempts;

public interface AttemptDao extends JpaRepository<Attempts, Integer>{

	List<Attempts> findByUserId(int userId);

	Attempts findTopByUserIdAndQuizIdOrderByStartedAtDesc(int userId, int quizId);

	List<Attempts> findByUserIdAndStatus(int userId, String string);
}
