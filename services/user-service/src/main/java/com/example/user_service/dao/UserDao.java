package com.example.user_service.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.user_service.model.User;

@Repository
public interface UserDao extends JpaRepository<User, Integer>{

	User findByEmail(String email);

}
