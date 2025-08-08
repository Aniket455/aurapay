package com.finpay.UserService.userservice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.finpay.UserService.dto.UserDTO;
import com.finpay.UserService.model.TokenResponse;
import com.finpay.UserService.model.User;

public interface UserService {
	public List<User> getAllUsers();

	public Optional<User> getUserByEmail(String email);

	public Optional<User> getUserById(Long id);

//    public User createUser(UserDTO user);

	public User registerUser(UserDTO userDTO);

	public TokenResponse loginUser(String email, String rawPassword);

	public User updateUserById(Long id, User updatedUser);

	public User updateUserByEmail(String email, User updatedUser);

	public void deleteUserById(Long id);

	public void deleteUserByEmail(String email);

	public boolean userExists(String email);

	public String getUserEmailById(Long userId);
	
	public void updateBalance(String email, BigDecimal amount);
	
	public boolean hasSufficientBalance(String email, BigDecimal amount);


	public BigDecimal getUserBalance(String email);

}
