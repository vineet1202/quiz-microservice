package com.example.user_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.user_service.dao.UserDao;
import com.example.user_service.exception.UserNotFoundException;
import com.example.user_service.model.User;

@Service
public class UserService {
	
	@Autowired
	private UserDao userDao;
	
	private BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(12);

	public User getUserById(int userId) {
		return userDao.findById(userId).orElseThrow(() -> new UserNotFoundException(String.valueOf(userId)));
	}

	public User getUserByEmail(String email) {
		return userDao.findByEmail(email);
	}

	public User createUser(User user) {
		user.setPassword(encoder.encode(user.getPassword()));
		return userDao.save(user);
	}

}
