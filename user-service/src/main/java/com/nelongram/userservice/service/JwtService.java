package com.nelongram.userservice.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class JwtService {
	
	private final SecretKey secretKey;
	private final long accessExpiration;
	private final long refreshExpiration;
	private final RedisTemplate<String, String> redisTemplate;
	
	public JwtService(
		@Value("${jwt.secret}") String secret,
		@Value("${jwt.access-token-expiration}") long accessExpiration,
		@Value("${jwt.refresh-token-expiration}") long refreshExpiration,
		RedisTemplate<String, String> redisTemplate
	) {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.accessExpiration = accessExpiration;
		this.refreshExpiration = refreshExpiration;
		this.redisTemplate = redisTemplate;
	}
	
	public String generateAccessToken(String userId, String email) {
		return buildToken(userId, email, accessExpiration);
	}
	
	public String generateRefreshToken(String userId, String email) {
		return buildToken(userId, email, refreshExpiration);
	}
	
	private String buildToken(String userId, String email, long expiration) {
		return Jwts.builder()
			.subject(userId)
			.claim("email", email)
			.issuedAt(new Date())
			.expiration(new Date(System.currentTimeMillis() + expiration))
			.signWith(secretKey)
			.compact();
	}
	
	public Claims extractClaims(String token) {
		return Jwts.parser()
			.verifyWith(secretKey)
			.build()
			.parseSignedClaims(token)
			.getPayload();
	}
	
	public String extractUserId(String token) {
		return extractClaims(token).getSubject();
	}
	
	public boolean isTokenValid(String token) {
		try {
			// Проверяем blacklist в Redis
			Boolean isBlacklisted = redisTemplate.hasKey("blacklist:" + token);
			if (Boolean.TRUE.equals(isBlacklisted)) return false;
			
			extractClaims(token);
			return true;
		} catch (JwtException e) {
			return false;
		}
	}
	
	// Logout — добавляем токен в blacklist с TTL до истечения
	public void invalidateToken(String token) {
		try {
			Claims claims = extractClaims(token);
			long ttl = claims.getExpiration().getTime() - System.currentTimeMillis();
			if (ttl > 0) {
				redisTemplate.opsForValue()
					.set("blacklist:" + token, "true", ttl, TimeUnit.MILLISECONDS);
			}
		} catch (JwtException ignored) {
		}
	}
	
	public long getAccessExpiration() {
		return accessExpiration;
	}
}
