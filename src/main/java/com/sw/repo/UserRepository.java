package com.sw.repo;

import java.util.List;
import java.util.Optional;

import com.sw.vo.UserVO;

public interface UserRepository {
	public List<UserVO> getAllUsers();
	
	public UserVO getUser(Long userId);
	
	public List<UserVO> createUser(UserVO vo);
	
	public Optional<UserVO> findByUsername(String username);
}
