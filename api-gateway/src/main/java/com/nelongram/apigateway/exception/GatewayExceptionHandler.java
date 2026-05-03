package com.nelongram.apigateway.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GatewayExceptionHandler {
	
	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.BAD_GATEWAY)
	public Map<String, String> handleGeneral(Exception ex) {
		return Map.of(
			"error",   "Service unavailable",
			"message", ex.getMessage() != null ? ex.getMessage() : "Unknown error"
		);
	}
}