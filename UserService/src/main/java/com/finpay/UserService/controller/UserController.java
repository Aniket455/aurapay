package com.finpay.UserService.controller;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.context.SecurityContextHolder;
import com.finpay.UserService.Exceptions.UserAlreadyExistException;
import com.finpay.UserService.Exceptions.UserNotFoundException;
import com.finpay.UserService.config.JwtUtil;
import com.finpay.UserService.dto.UserDTO;
import com.finpay.UserService.model.TokenResponse;
import com.finpay.UserService.model.Transaction;
import com.finpay.UserService.model.User;
import com.finpay.UserService.model.UserBalanceDTO;
import com.finpay.UserService.userservice.TransactionServiceClient;
import com.finpay.UserService.userservice.UserService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

@CrossOrigin(origins = "*") // Adjust as needed
@RestController
@RequestMapping("/api/users")
public class UserController {

	
	  @Autowired
	    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;
    
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	 @Autowired
	    private TransactionServiceClient transactionServiceClient;

	 
//	 http://localhost:8088/api/users/1/transactions
	 @GetMapping("/{userId}/transactions")
	 public List<Transaction> getUserTransactions(
	     @PathVariable Long userId,
	     @RequestParam(required = false) String status,
	     @RequestParam(required = false) BigDecimal minAmount,
	     @RequestParam(required = false) BigDecimal maxAmount) {
	     
	     return transactionServiceClient.getUserTransactions(userId, status, minAmount, maxAmount);
	 }

	   @PutMapping("/update-balance")
	    public ResponseEntity<Void> updateBalance(@RequestParam String email, @RequestParam BigDecimal amount) {
	        userService.updateBalance(email, amount);
	        return ResponseEntity.ok().build();
	    }

	   @GetMapping("/has-sufficient-balance")
	    public ResponseEntity<Boolean> hasSufficientBalance(@RequestParam String email, @RequestParam BigDecimal amount) {
	        boolean hasBalance = userService.hasSufficientBalance(email, amount);
	        return ResponseEntity.ok(hasBalance);
	    }
	   
//	   @GetMapping("/email/{email:.+}")
//	   public ResponseEntity<?> getUserByEmail(@PathVariable String email) {
//	       try {
//	           Optional<User> userOptional = userService.getUserByEmail(email);
//	           
//	           if (userOptional.isPresent()) {
//	               User user = userOptional.get();
//	               UserBalanceDTO userDTO = new UserBalanceDTO(user.getId(), user.getEmail(), user.getBalance());
//	               return ResponseEntity.ok(userDTO);
//	           } else {
//	               Map<String, String> errorResponse = new HashMap<>();
//	               errorResponse.put("message", "User not found with email: " + email);
//	               return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
//	           }
//	       } catch (IllegalArgumentException e) {
//	           Map<String, String> errorResponse = new HashMap<>();
//	           errorResponse.put("message", e.getMessage());
//	           return ResponseEntity.badRequest().body(errorResponse);
//	       } catch (UserNotFoundException e) {
//	           Map<String, String> errorResponse = new HashMap<>();
//	           errorResponse.put("message", e.getMessage());
//	           return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
//	       }
//	   }

	   @GetMapping("/email")
	   public ResponseEntity<UserBalanceDTO> getUserByEmail(@RequestParam("email") String email) {
	       Optional<User> userOptional = userService.getUserByEmail(email);

	       if (userOptional.isPresent()) {
	           User user = userOptional.get();
	           return ResponseEntity.ok(new UserBalanceDTO(user.getId(), user.getEmail(), user.getBalance()));
	       } else {
	           return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
	       }
	   }




//
  @PostMapping("/register")
    public ResponseEntity<TokenResponse> registerUser(@RequestBody UserDTO userDto) {
        try {
            User registeredUser = userService.registerUser(userDto);
            
            String accessToken = jwtUtil.generateToken(registeredUser.getEmail());
            String refreshToken = jwtUtil.generateRefreshToken(registeredUser.getEmail());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new TokenResponse("User registered successfully", accessToken, refreshToken));
        } catch (UserAlreadyExistException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new TokenResponse("User already exists", null, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new TokenResponse("Registration failed", null, null));
        }
    }
      
    
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<User> getUserProfile() {
        String email = getCurrentUserEmail();
        User user = userService.getUserByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return ResponseEntity.ok(user);
    }
    
    private String getCurrentUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        }
        return principal.toString();
    }
   
    
    @PutMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> updateUserProfile(@RequestBody UserDTO userProfileDTO) {
        String email = getCurrentUserEmail();
        User updatedUser = new User.Builder()
                .username(userProfileDTO.getUsername())
                .password(userProfileDTO.getPassword()) // Will be encrypted in service
                .build();
        userService.updateUserByEmail(email, updatedUser);
        return ResponseEntity.ok("User profile updated successfully.");
    }

	    @PutMapping("/profile/change-password")
	    @PreAuthorize("hasRole('USER')")
	    public ResponseEntity<String> changePassword(@RequestParam("oldPassword") String oldPassword,
	                                                 @RequestParam("newPassword") String newPassword) {
	        String email = getCurrentUserEmail();
	        User user = userService.getUserByEmail(email)
	                .orElseThrow(() -> new UserNotFoundException("User not found"));
	
	        // Validate old password
	        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
	            return ResponseEntity.badRequest().body("Old password is incorrect.");
	        }
	
	        // Update password
	        User updatedUser = new User.Builder()
	                .password(newPassword) // Will be encrypted in service
	                .build();
	        userService.updateUserByEmail(email, updatedUser);
	
	        return ResponseEntity.ok("Password changed successfully.");
	    }
	    
	    @GetMapping("/exists")
	    public ResponseEntity<Boolean> checkUserExists(@RequestParam String email) {
	        boolean exists = userService.userExists(email);
	        return ResponseEntity.ok(exists);
	    }
	    
	    @GetMapping("/{email}/balance")
	    public ResponseEntity<?> getBalance(@PathVariable String email) {
	        try {
	            BigDecimal balance = userService.getUserBalance(email);
	            return ResponseEntity.ok(Collections.singletonMap("balance", balance));
	        } catch (Exception e) {
	            return ResponseEntity.badRequest().body(Collections.singletonMap("message", e.getMessage()));
	        }
	    }


//
//
//    // Update user by ID
//    @PutMapping("/{id}")
//    public ResponseEntity<User> updateUserById(@PathVariable Long id, @RequestBody User updatedUser) {
//        try {
//            User user = userService.updateUserById(id, updatedUser);
//            return new ResponseEntity<>(user, HttpStatus.OK);
//        } catch (UserNotFoundException e) {
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        } catch (IllegalArgumentException e) {
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//        }
//    }
//
//    // Update user by email
//    @PutMapping("/email/{email}")
//    public ResponseEntity<User> updateUserByEmail(@PathVariable String email, @RequestBody User updatedUser) {
//        try {
//            User user = userService.updateUserByEmail(email, updatedUser);
//            return new ResponseEntity<>(user, HttpStatus.OK);
//        } catch (UserNotFoundException e) {
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        } catch (IllegalArgumentException e) {
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//        }
//    }
//
//    // Delete user by ID
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteUserById(@PathVariable Long id) {
//        try {
//            userService.deleteUserById(id);
//            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//        } catch (UserNotFoundException e) {
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        } catch (IllegalArgumentException e) {
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//        }
//    }
//
//    // Delete user by email
//    @DeleteMapping("/email/{email}")
//    public ResponseEntity<Void> deleteUserByEmail(@PathVariable String email) {
//        try {
//            userService.deleteUserByEmail(email);
//            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//        } catch (UserNotFoundException e) {
//            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//        } catch (IllegalArgumentException e) {
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//        }
//    }
	    

	    // Get all users
//	    @GetMapping
//	    public ResponseEntity<List<User>> getAllUsers() {
//	        List<User> users = userService.getAllUsers();
//	        return new ResponseEntity<>(users, HttpStatus.OK);
//	    }
	//
//	    // Get user by ID
//	    @GetMapping("/{id}")
//	    public ResponseEntity<User> getUserById(@PathVariable Long id) {
//	        return userService.getUserById(id)
//	                .map(user -> new ResponseEntity<>(user, HttpStatus.OK))
//	                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//	    }
	//
//	    // Get user by email
//	    @GetMapping("/email/{email}")
//	    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
//	        return userService.getUserByEmail(email)
//	                .map(user -> new ResponseEntity<>(user, HttpStatus.OK))
//	                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//	    }
}
