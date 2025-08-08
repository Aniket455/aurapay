//package com.finpay.UserService.config;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import io.jsonwebtoken.io.Decoders;
//import io.jsonwebtoken.security.Keys;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.security.Key;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.function.Function;
//
//import javax.annotation.PostConstruct;
//
//@Component
//public class JwtUtil {
//	
//
//    private final long EXPIRATION_TIME = 1000 * 60 * 60 * 10; // 10 hours
//    
//    private final long REFRESH_EXPIRATION_TIME = 1000 * 60 * 60 * 24 * 7; 
//    
//    @Value("${jwt.secret}")
//    private String secretString;
//    
//    private Key key; // Remove final modifier
//    
//    @PostConstruct
//    public void init() {
//        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretString));
//    }
//
//    // Generate Token
//    public String generateToken(String email) {
//        Map<String, Object> claims = new HashMap<>();
//        return createToken(claims, email);
//    }
//
//
//public String generateToken(String email) {
//    long expirationTime = 1000 * 60 * 60 * 24; // 24 hours
//    return Jwts.builder()
//            .setSubject(email)
//            .setIssuedAt(new Date())  // Current timestamp
//            .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) // Set expiry
//            .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
//            .compact();
//}
//    // Validate Token
//    public boolean validateToken(String token, String email) {
//        final String extractedEmail = extractEmail(token);
//        return (extractedEmail.equals(email) && !isTokenExpired(token));
//    }
//
//    // Extract Email from Token
//    public String extractEmail(String token) {
//        return extractClaim(token, Claims::getSubject);
//    }
//
//    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
//        final Claims claims = extractAllClaims(token);
//        return claimsResolver.apply(claims);
//    }
//
////    private Claims extractAllClaims(String token) {
////        return Jwts.parserBuilder()
////            .setSigningKey(key)  // Use the same key object here
////            .build()
////            .parseClaimsJws(token)
////            .getBody();
////    }
//    
//    private Claims extractAllClaims(String token) {
//        return Jwts.parserBuilder()
//            .setSigningKey(key)
//            .setAllowedClockSkewSeconds(60)  // Allows 1-minute clock skew
//            .build()
//            .parseClaimsJws(token)
//            .getBody();
//    }
//
//    public String generateRefreshToken(String email) {
//        return Jwts.builder()
//            .setSubject(email)
//            .setIssuedAt(new Date())
//            .setExpiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION_TIME))
//            .signWith(key)
//            .compact();
//    }
//
//    private boolean isTokenExpired(String token) {
//        return extractExpiration(token).before(new Date());
//    }
//
//    private Date extractExpiration(String token) {
//        return extractClaim(token, Claims::getExpiration);
//    }
//}

package com.finpay.UserService.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import javax.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 10; // 10 hours
    private static final long REFRESH_EXPIRATION_TIME = 1000 * 60 * 60 * 24 * 7; // 7 days

    @Value("${jwt.secret}")
    private String secretString;

    private Key key;

    public Key getKey() {
        return key;
    }

    
    
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretString));
    }
    
    

    // Generate Access Token
    public String generateToken(String email) {
        return createToken(new HashMap<>(), email, EXPIRATION_TIME);
    }

    // Generate Refresh Token
    public String generateRefreshToken(String email) {
        return createToken(new HashMap<>(), email, REFRESH_EXPIRATION_TIME);
    }

    // Create Token
    private String createToken(Map<String, Object> claims, String subject, long expirationTime) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateRefreshToken(String refreshToken) {
        try {
            // Parse token and ensure it's valid
            Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(refreshToken);
            return true; // If no exceptions, the token is valid
        } catch (ExpiredJwtException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token expired, please login again");
        } catch (JwtException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }



    public String extractEmail(String token) {
        try {
            return extractClaim(token, Claims::getSubject);
        } catch (JwtException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }


    // Extract Specific Claims
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Extract All Claims
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token expired, please login again");
        } catch (JwtException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }


    // Check if Token is Expired
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Extract Expiration Date
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}

