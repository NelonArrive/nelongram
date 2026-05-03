package com.nelongram.userservice.controller;

import com.nelongram.userservice.dto.*;
import com.nelongram.userservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	private final AuthService authService;
	
	public AuthController(AuthService authService) {
		this.authService = authService;
	}
	
	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}
	
	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}
	
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(
		@RequestHeader("Authorization") String authHeader
	) {
		String token = authHeader.substring(7);
		authService.logout(token);
		return ResponseEntity.noContent().build();
	}
}