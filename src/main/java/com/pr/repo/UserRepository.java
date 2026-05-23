package com.pr.repo;

import java.util.List;

import com.pr.vo.UserVO;

public interface UserRepository {
	void saveUser();
	List<UserVO> getUsers();
}
