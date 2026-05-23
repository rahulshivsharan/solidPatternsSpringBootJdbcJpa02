package com.pr.repo;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.pr.entity.UserEntity;
import com.pr.exception.UserRepositoryException;
import com.pr.vo.UserVO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
@Profile("jpaRepo")
public class JPAUserRepository implements UserRepository{
	
	@PersistenceContext
	private EntityManager em;

	@Override
	public void saveUser() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<UserVO> getUsers() {
		try {
			TypedQuery<UserEntity> query = em.createQuery("select u from UserEntity u", UserEntity.class); 
			List<UserEntity> userList = query.getResultList();
			
			List<UserVO> list  = userList.stream().map((entity) -> new UserVO(entity)).collect(Collectors.toList());			
			return list;
		}catch(Exception e) {
			throw new UserRepositoryException("Failed to fetch users", e);
		}
		
	}
}
