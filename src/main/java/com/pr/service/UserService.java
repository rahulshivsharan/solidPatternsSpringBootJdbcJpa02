package com.pr.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pr.repo.UserRepository;
import com.pr.vo.UserVO;

@Service
public class UserService {
		
	private final UserRepository repo;
	
	
	public UserService(UserRepository repo) {
		this.repo = repo;
	}	

	
	@Transactional
	public List<UserVO> getUsers(){
		return repo.getUsers();
	}
}
