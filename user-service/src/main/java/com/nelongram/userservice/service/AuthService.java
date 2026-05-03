package com.nelongram.userservice.service;

import com.nelongram.userservice.domain.User;
import com.nelongram.userservice.dto.*;
import com.nelongram.userservice.exception.UserAlreadyExistsException;
import com.nelongram.userservice.repository.UserRepository;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;
	
	public AuthService(
		UserRepository userRepository,
		PasswordEncoder passwordEncoder,
		JwtService jwtService,
		AuthenticationManager authenticationManager
	) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.authenticationManager = authenticationManager;
	}
	
	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new UserAlreadyExistsException("Email already in use");
		}
		if (userRepository.existsByUsername(request.username())) {
			throw new UserAlreadyExistsException("Username already taken");
		}
		
		User user = new User();
		user.setUsername(request.username());
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		
		User saved = userRepository.save(user);
		
		String accessToken = jwtService.generateAccessToken(
			saved.getId().toString(), saved.getEmail());
		String refreshToken = jwtService.generateRefreshToken(
			saved.getId().toString(), saved.getEmail());
		
		return AuthResponse.of(accessToken, refreshToken, jwtService.getAccessExpiration());
	}
	
	public AuthResponse login(LoginRequest request) {
		// AuthenticationManager проверит пароль и кинет исключение если неверный
		authenticationManager.authenticate(
			new UsernamePasswordAuthenticationToken(request.email(), request.password())
		);
		
		User user = userRepository.findByEmail(request.email())
			.orElseThrow(() -> new BadCredentialsException("User not found"));
		
		String accessToken = jwtService.generateAccessToken(
			user.getId().toString(), user.getEmail());
		String refreshToken = jwtService.generateRefreshToken(
			user.getId().toString(), user.getEmail());
		
		return AuthResponse.of(accessToken, refreshToken, jwtService.getAccessExpiration());
	}
	
	public void logout(String token) {
		jwtService.invalidateToken(token);
	}
}