package com.finpay.UserService.userservice;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finpay.UserService.Exceptions.UserAlreadyExistException;
import com.finpay.UserService.Exceptions.UserNotFoundException;
import com.finpay.UserService.config.JwtUtil;
import com.finpay.UserService.dto.UserDTO;
import com.finpay.UserService.dto.UserRegisteredEvent;
import com.finpay.UserService.model.RefreshToken;
import com.finpay.UserService.model.Role;
import com.finpay.UserService.model.TokenResponse;
import com.finpay.UserService.model.Transaction;
import com.finpay.UserService.model.User;
import com.finpay.UserService.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private TransactionServiceClient transactionServiceClient;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	RefreshTokenService refreshTokenService;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private KafkaProducer kafkaProducer;

	// Get all users
	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	// Get user by ID
	public Optional<User> getUserById(Long id) {
		if (id == null) {
			throw new IllegalArgumentException("User ID cannot be null");
		}
		return Optional.ofNullable(userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found")));
	}

	// Get user by email
	public Optional<User> getUserByEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email cannot be null or empty");
		}
		return Optional.ofNullable(userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("User with ID " + email + " not found")));
	}

	// User registration
	public User registerUser(UserDTO userDTO) {
		if (userRepository.existsByEmail(userDTO.getEmail())) {
			throw new UserAlreadyExistException("User with email " + userDTO.getEmail() + " already exists");
		}

		User user = new User.Builder().username(userDTO.getUsername()).email(userDTO.getEmail())
				.password(passwordEncoder.encode(userDTO.getPassword())).role(Role.USER) // Default role as USER
				.build();

		User savedUser = userRepository.save(user);

		// Generate & Save Refresh Token
		RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());
		System.out.println("Generated Refresh Token: " + refreshToken.getToken()); // Debugging
		ObjectMapper mapper = new ObjectMapper();
		UserRegisteredEvent event = new UserRegisteredEvent(savedUser.getId(), savedUser.getUsername(),
				savedUser.getEmail());
		kafkaProducer.sendUserEvent(event);
		return savedUser;
	}

	@Override
	public TokenResponse loginUser(String email, String rawPassword) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("Invalid credentials"));

		if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
			throw new UserNotFoundException("Invalid credentials");
		}

		// Generate Access Token
		String accessToken = jwtUtil.generateToken(email);

		// Generate Refresh Token
		RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

		return new TokenResponse("Login successful", accessToken, refreshToken.getToken());
	}

	// Update user by ID
	public User updateUserById(Long id, User updatedUser) {
		if (id == null) {
			throw new IllegalArgumentException("User ID cannot be null");
		}

		if (updatedUser == null) {
			throw new IllegalArgumentException("Updated user cannot be null");
		}

		return userRepository.findById(id).map(existingUser -> {
			// Only update non-null fields
			if (updatedUser.getUsername() != null) {
				existingUser.setUsername(updatedUser.getUsername());
			}

			if (updatedUser.getEmail() != null) {
				existingUser.setEmail(updatedUser.getEmail());
			}

			if (updatedUser.getPassword() != null) {
				existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
			}

			if (updatedUser.getRole() != null) {
				existingUser.setRole(updatedUser.getRole());
			}

			return userRepository.save(existingUser);
		}).orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
	}

	// Update user by email
	public User updateUserByEmail(String email, User updatedUser) {
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email cannot be null or empty");
		}

		if (updatedUser == null) {
			throw new IllegalArgumentException("Updated user cannot be null");
		}

		return userRepository.findByEmail(email).map(existingUser -> {
			// Only update non-null fields
			if (updatedUser.getUsername() != null) {
				existingUser.setUsername(updatedUser.getUsername());
			}

			if (updatedUser.getPassword() != null) {
				existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
			}

			if (updatedUser.getRole() != null) {
				existingUser.setRole(updatedUser.getRole());
			}

			// Don't update email since we're using it as the identifier

			return userRepository.save(existingUser);
		}).orElseThrow(() -> new UserNotFoundException("User with email " + email + " not found"));
	}

	// Delete user by ID
	public void deleteUserById(Long id) {
		if (!userRepository.existsById(id)) {
			throw new UserNotFoundException("User with ID " + id + " not found");
		}
		userRepository.deleteById(id);
	}

	// Delete user by email
	public void deleteUserByEmail(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("User with email " + email + " not found"));

		userRepository.delete(user);
	}

	// Create new user with builder pattern
//	    public User createUser(UserDTO userDTO) {
//	        if (userDTO == null) {
//	            throw new IllegalArgumentException("User cannot be null");
//	        }
	//
//	        if (userDTO.getEmail() == null || userDTO.getEmail().trim().isEmpty()) {
//	            throw new IllegalArgumentException("User email cannot be null or empty");
//	        }
	//
//	        if (userRepository.existsByEmail(userDTO.getEmail())) {
//	            throw new UserAlreadyExistException("User with email " + userDTO.getEmail() + " already exists");
//	        }
	//
//	        User user = new User.Builder()
//	                .username(userDTO.getUsername())
//	                .email(userDTO.getEmail())
//	                .password(passwordEncoder.encode(userDTO.getPassword()))
//	                .role(userDTO.getRole())
//	                .build();
	//
//	        return userRepository.save(user);
//	    }

	public boolean userExists(String email) {
		return userRepository.findByEmail(email).isPresent();
	}

	public String getUserEmailById(Long userId) {
		return userRepository.findById(userId).map(User::getEmail) // Assuming User entity has `getEmail()`
				.orElseThrow(() -> new RuntimeException("User not found"));
	}

	public Transaction refundUserTransaction(Long transactionId) {
		ResponseEntity<Transaction> response = transactionServiceClient.refundTransaction(transactionId);
		if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
			return response.getBody();
		} else {
			throw new RuntimeException("Transaction refund failed or transaction not found.");
		}
	}

	@Transactional
	public void updateBalance(String email, BigDecimal amount) {
		Optional<User> optionalUser = userRepository.findByEmail(email);

		if (!optionalUser.isPresent()) {
			throw new RuntimeException("User not found with email: " + email);
		}

		User user = optionalUser.get();
		BigDecimal newBalance = user.getBalance().add(amount);

		if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
			throw new RuntimeException("Insufficient balance for user: " + email);
		}

		user.setBalance(newBalance);
		userRepository.save(user);
	}

	// ✅ New API for balance check before refund
	public boolean hasSufficientBalance(String email, BigDecimal amount) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found with email: " + email));

		return user.getBalance().compareTo(amount) >= 0;
	}

	public BigDecimal getUserBalance(String email) {
		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
		return user.getBalance();
	}

}
