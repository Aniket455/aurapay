package com.finpay.UserService.userservice;
//
//import com.finpay.UserService.exception.TokenRefreshException;
//import com.finpay.UserService.model.RefreshToken;
//import com.finpay.UserService.model.User;
//import com.finpay.UserService.repository.RefreshTokenRepository;
//import com.finpay.UserService.repository.UserRepository;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.time.Instant;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//public class RefreshTokenService {
//	@Autowired
//	private UserRepository userRepository;
//
//
//    private final RefreshTokenRepository refreshTokenRepository;
//
//    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
//        this.refreshTokenRepository = refreshTokenRepository;
//    }
//
//    public RefreshToken createRefreshToken(Long userId) {
//    	User user = userRepository.findById(userId)
//    	        .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
//    	    
//        RefreshToken refreshToken = new RefreshToken.Builder()
//                .token(UUID.randomUUID().toString())
//                .expiryDate(Instant.now().plusSeconds(604800)) // 7 days validity
//                .user(user)
//                .build();
//
//        return refreshTokenRepository.save(refreshToken);
//    }
//
//    public Optional<RefreshToken> findByToken(String token) {
//        return refreshTokenRepository.findByToken(token);
//    }
//
//    public void verifyExpiration(RefreshToken token) {
//        if (token.getExpiryDate().isBefore(Instant.now())) {
//            refreshTokenRepository.delete(token);
//            throw new TokenRefreshException("Refresh token has expired. Please log in again.");
//        }
//    }
//
//    public void deleteRefreshToken(Long userId) {
//        refreshTokenRepository.deleteByUserId(userId);
//    }
//    
//    public void delete(RefreshToken refreshToken) {
//        refreshTokenRepository.delete(refreshToken);
//    }
//
//    public void replaceOldRefreshToken(RefreshToken oldToken, String newToken) {
//        oldToken.setToken(newToken);
//        oldToken.setExpiryDate(Instant.now().plusMillis(REFRESH_EXPIRATION_TIME));
//        refreshTokenRepository.save(oldToken);
//    }
//
//}


import com.finpay.UserService.exception.TokenRefreshException;
import com.finpay.UserService.model.RefreshToken;
import com.finpay.UserService.model.User;
import com.finpay.UserService.repository.RefreshTokenRepository;
import com.finpay.UserService.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    // Expiration time for refresh tokens (7 days)
    private static final long REFRESH_EXPIRATION_TIME = 604800; // in seconds

    @Autowired
    public RefreshTokenService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new com.finpay.UserService.Exceptions.UserNotFoundException("User not found with id: " + userId));

        RefreshToken refreshToken = new RefreshToken.Builder()
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusSeconds(REFRESH_EXPIRATION_TIME))
                .user(user)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public void verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new TokenRefreshException("Refresh token has expired. Please log in again.");
        }
    }

    public void deleteRefreshToken(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    public void delete(RefreshToken refreshToken) {
        refreshTokenRepository.delete(refreshToken);
    }

    public void replaceOldRefreshToken(RefreshToken oldToken, String newToken) {
        oldToken.setToken(newToken);
        oldToken.setExpiryDate(Instant.now().plusSeconds(REFRESH_EXPIRATION_TIME));
        refreshTokenRepository.save(oldToken);
    }
}

