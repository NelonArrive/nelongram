package com.nelongram.apigateway.filter;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@Order(1)
public class JwtAuthenticationFilter implements Filter {
	
	private static final List<String> PUBLIC_PATHS = List.of(
		"/api/auth/register",
		"/api/auth/login",
		"/actuator/health"
	);
	
	private final SecretKey secretKey;
	
	public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret) {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}
	
	@Override
	public void doFilter(ServletRequest servletRequest,
	                     ServletResponse servletResponse,
	                     FilterChain chain) throws IOException, ServletException {
		
		HttpServletRequest request = (HttpServletRequest) servletRequest;
		HttpServletResponse response = (HttpServletResponse) servletResponse;
		
		String path = request.getRequestURI();
		
		// Публичные пути — пропускаем без проверки
		if (PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
			chain.doFilter(request, response);
			return;
		}
		
		String authHeader = request.getHeader("Authorization");
		
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			sendUnauthorized(response, "Missing or invalid Authorization header");
			return;
		}
		
		String token = authHeader.substring(7);
		
		try {
			Claims claims = Jwts.parser()
				.verifyWith(secretKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
			
			// Прокидываем userId и email дальше как заголовки
			// MutableHttpServletRequest — обёртка, см. ниже
			MutableHttpServletRequest mutableRequest =
				new MutableHttpServletRequest(request);
			mutableRequest.putHeader("X-User-Id", claims.getSubject());
			mutableRequest.putHeader("X-User-Email", claims.get("email", String.class));
			
			chain.doFilter(mutableRequest, response);
			
		} catch (JwtException e) {
			sendUnauthorized(response, "Invalid or expired token");
		}
	}
	
	private void sendUnauthorized(HttpServletResponse response, String message)
		throws IOException {
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.getWriter().write("""
			{"error": "%s"}
			""".formatted(message));
	}
}