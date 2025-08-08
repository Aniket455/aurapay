package com.finpay.UserService.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.finpay.UserService.userservice.CustomUserDetailsService;
import com.finpay.UserService.userservice.UserService;

@Configuration
public class SecurityConfig {
	
	private final CustomUserDetailsService customUserDetailsService;
    private final JwtFilter jwtFilter;

	public SecurityConfig(CustomUserDetailsService customUserDetailsService, JwtFilter jwtFilter) {
	    this.customUserDetailsService = customUserDetailsService;
	    this.jwtFilter = jwtFilter;
	}



    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);  // No error now
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }



    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .authorizeHttpRequests()
                .antMatchers("/api/users/**").permitAll()
//                .antMatchers("/api/auth/**", "/api/users/register").permitAll()  // Allow Register API
//                .antMatchers("/api/users/**").hasRole("USER")  // Accessible only to USER
//                .antMatchers("/api/admin/**").hasRole("ADMIN") // Accessible only to ADMIN
//                .anyRequest().authenticated()
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    
}
