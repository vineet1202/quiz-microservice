package com.example.question_service.dao;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.question_service.model.Question;

@Repository
public interface QuestionDao extends JpaRepository<Question, Integer>{

	List<Question> findByCategoryIgnoreCase(String category);

	@Query(value = "Select q.id from question q where q.category=:category order by random() limit :num", nativeQuery = true)
	List<Integer> findRandomQuestionsByCategory(String category, int num);
	
}
