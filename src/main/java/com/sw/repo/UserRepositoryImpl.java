package com.sw.repo;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.sw.entity.User;
import com.sw.vo.UserVO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
@Transactional
public class UserRepositoryImpl implements UserRepository{

	@PersistenceContext
	private EntityManager entityManager;
	
	@Override
	public List<UserVO> getAllUsers() {
		List<UserVO> list = null;
		try {
			
			List<User> userList = entityManager.createQuery("SELECT u FROM User u", User.class).getResultList();
			list = userList.stream()
							.map(entity -> {
									return new UserVO(entity);
							}).collect(Collectors.toList());
			
			
			return list;
		}catch(Exception e) {
			throw new RuntimeException("Not able to getUsers ",e);
		}
		
	}

	
	@Override
	public UserVO getUser(Long userId) {
		throw new RuntimeException("Not able to fetch User");
	}

	
	@Override
	public List<UserVO> createUser(UserVO vo) {
		List<UserVO> list = null;
		try {
			User entity = new User();
			entity.setUsername(vo.getUsername());
			entity.setPassword(vo.getPassword());
			entityManager.persist(entity);
			
			List<User> userList = entityManager.createQuery("SELECT u FROM User u", User.class).getResultList();
			list = userList.stream()
							.map((userEntity) -> {
									return new UserVO(userEntity);
							}).collect(Collectors.toList());
			
			
			return list;
		}catch(Exception e) {
			throw new RuntimeException("Not able to create user ", e);
		}		
		
	}


	@Override
	public Optional<UserVO> findByUsername(String username) {
		try {
			String queryString = "SELECT u FROM User u WHERE u.username = :username";
			List<User> userList = this.entityManager.createQuery(queryString, User.class)
													.setParameter("username", username)
													.getResultList();
			
			
			Optional<UserVO> opt = userList.stream()
											.map((userEntity) -> {
													return new UserVO(userEntity);
											})
											.findFirst();
						
			
			return opt;
		}catch(Exception e) {
			throw new RuntimeException("Not able to find user by username "+username, e);
		}		
	}

}
