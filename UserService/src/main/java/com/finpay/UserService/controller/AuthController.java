package com.finpay.UserService.controller;

import org.springframework.web.bind.annotation.*;
import com.finpay.UserService.config.JwtUtil;
import com.finpay.UserService.model.RefreshToken;
import com.finpay.UserService.model.RefreshTokenRequest;
import com.finpay.UserService.model.TokenResponse;
import com.finpay.UserService.model.User;
import com.finpay.UserService.userservice.RefreshTokenService;
import com.finpay.UserService.userservice.UserService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.finpay.UserService.dto.AuthRequest;
import com.finpay.UserService.exception.TokenExpiredException;
import com.finpay.UserService.exception.TokenRefreshException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final RefreshTokenService refreshTokenService;

	public AuthController(RefreshTokenService refreshTokenService) {
		this.refreshTokenService = refreshTokenService;
	}

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired

	UserService userService;

	@Autowired
	private JwtUtil jwtUtil;

//    @PostMapping("/login")
//    public ResponseEntity<String> login(@RequestBody AuthRequest authRequest) {
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));
//
//        String token = jwtUtil.generateToken(authRequest.getEmail());
//
//        return ResponseEntity.ok(token);
//    }

//    http://localhost:8088/api/auth/login
	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@RequestBody AuthRequest authRequest) {
		TokenResponse tokenResponse = userService.loginUser(authRequest.getEmail(), authRequest.getPassword());
		return ResponseEntity.ok(tokenResponse);
	}

//    @PostMapping("/refresh-token")
//    public ResponseEntity<TokenResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
//        Optional<RefreshToken> refreshTokenOptional = refreshTokenService.findByToken(request.getRefreshToken());
//
//        if (!refreshTokenOptional.isPresent()) {
//            return ResponseEntity.badRequest().body(new TokenResponse("Invalid refresh token", null,null));
//        }
//
//
//        RefreshToken refreshToken = refreshTokenOptional.get();
//        refreshTokenService.verifyExpiration(refreshToken);
//
//        String newAccessToken = jwtUtil.generateToken(refreshToken.getUser().getEmail());
//
//        return ResponseEntity.ok(new TokenResponse("Token refreshed successfully", newAccessToken));
//    }
//    @PostMapping("/refresh-token")
//    public ResponseEntity<TokenResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
//        Optional<RefreshToken> refreshTokenOptional = refreshTokenService.findByToken(request.getRefreshToken());
//
//        if (!refreshTokenOptional.isPresent()) {
//            return ResponseEntity.badRequest().body(new TokenResponse("Invalid refresh token", null, null));
//        }
//
//        RefreshToken refreshToken = refreshTokenOptional.get();
//
//        try {
//            refreshTokenService.verifyExpiration(refreshToken);
//        } catch (TokenExpiredException e) {
//            refreshTokenService.delete(refreshToken); // Remove expired refresh token
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                .body(new TokenResponse("Refresh token expired, please log in again", null, null));
//        }
//
//        // Generate new access token
//        String newAccessToken = jwtUtil.generateToken(refreshToken.getUser().getEmail());
//
//        // Generate a new refresh token (optional)
//        String newRefreshToken = jwtUtil.generateRefreshToken(refreshToken.getUser().getEmail());
//        
//        // Save new refresh token in DB (optional)
//        refreshTokenService.replaceOldRefreshToken(refreshToken, newRefreshToken);
//
//        return ResponseEntity.ok(new TokenResponse("Token refreshed successfully", newAccessToken, newRefreshToken));
//    }

//    @PostMapping("/refresh-token")
//    public ResponseEntity<TokenResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
//        Optional<RefreshToken> refreshTokenOptional = refreshTokenService.findByToken(request.getRefreshToken());
//
//        if (!refreshTokenOptional.isPresent()) {
//            return ResponseEntity.badRequest().body(new TokenResponse("Invalid refresh token", null, null));
//        }
//
//        try {
//            RefreshToken refreshToken = refreshTokenOptional.get();
//            refreshTokenService.verifyExpiration(refreshToken);
//            String newAccessToken = jwtUtil.generateToken(refreshToken.getUser().getEmail());
//
//            return ResponseEntity.ok(new TokenResponse("Token refreshed successfully", newAccessToken));
//
//        } catch (TokenRefreshException e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new TokenResponse("Token expired. Please login again.", null, null));
//        }
//    }

//    @PostMapping("/refresh-token")
//    public ResponseEntity<TokenResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
//        Optional<RefreshToken> refreshTokenOptional = refreshTokenService.findByToken(request.getRefreshToken());
//
//        if (!refreshTokenOptional.isPresent()) {
//            return ResponseEntity.badRequest().body(new TokenResponse("Invalid refresh token", null, null));
//        }
//
//        try {
//            RefreshToken refreshToken = refreshTokenOptional.get();
//            refreshTokenService.verifyExpiration(refreshToken);
//            String newAccessToken = jwtUtil.generateToken(refreshToken.getUser().getEmail());
//
//            return ResponseEntity.ok(new TokenResponse("Token refreshed successfully", newAccessToken, request.getRefreshToken()));
//
//        } catch (TokenRefreshException e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(new TokenResponse("Token expired. Please login again.", null, null));
//        }
//    }

	
	
	@PostMapping("/refresh-token")
	public ResponseEntity<Map<String, String>> refreshToken(@RequestBody Map<String, String> request) {
		// Get refresh token from the request body
		String refreshToken = request.get("refreshToken");
		System.out.println("JWT Secret Key: " + Base64.getEncoder().encodeToString(jwtUtil.getKey().getEncoded()));

		// Validate if the refresh token is missing
		if (refreshToken == null || refreshToken.isEmpty()) {
			Map<String, String> errorResponse = new HashMap<>();
			errorResponse.put("error", "Refresh token is missing");
			return ResponseEntity.badRequest().body(errorResponse);
		}

		try {
			// Validate and parse the refresh token
			Claims claims = Jwts.parserBuilder().setSigningKey(jwtUtil.getKey()) // Ensure JwtUtil exposes the key
					.build().parseClaimsJws(refreshToken).getBody();

			// Extract important properties (e.g., email/username)
			String email = claims.getSubject();

			// Ensure user exists and is valid
			Optional<User> userDetails = userService.getUserByEmail(email);

			if (userDetails==null) {
				Map<String, String> errorResponse = new HashMap<>();
				errorResponse.put("error", "Invalid user. Cannot refresh tokens.");
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
			}

			// Generate a new access token and new refresh token
			String newAccessToken = jwtUtil.generateToken(email);
			String newRefreshToken = jwtUtil.generateRefreshToken(email);

			// Build the success response
			Map<String, String> response = new HashMap<>();
			response.put("accessToken", newAccessToken);
			response.put("refreshToken", newRefreshToken);

			// Return tokens to the client
			return ResponseEntity.ok(response);

		} catch (ExpiredJwtException e) {
			Map<String, String> errorResponse = new HashMap<>();
			errorResponse.put("error", "Your refresh token has expired. Please log in again.");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
		} catch (JwtException e) {
			Map<String, String> errorResponse = new HashMap<>();
			errorResponse.put("error", "Invalid refresh token.");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
		} catch (Exception e) {
			// Log the error for debugging
			e.printStackTrace();

			Map<String, String> errorResponse = new HashMap<>();
			errorResponse.put("error", "An unexpected error occurred while refreshing tokens.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
		}
	}

}
