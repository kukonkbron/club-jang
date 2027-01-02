package com.kuko.Taekwondo.controller;

import com.kuko.Taekwondo.service.GoogleCalendarService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/google-calendar")
public class GoogleCalendarController {

	private final GoogleCalendarService googleCalendarService;
	private final String frontendRedirectUrl;

	public GoogleCalendarController(GoogleCalendarService googleCalendarService,
			@Value("${google.calendar.frontend-redirect-url:http://localhost:5173/agenda}") String frontendRedirectUrl) {
		this.googleCalendarService = googleCalendarService;
		this.frontendRedirectUrl = frontendRedirectUrl;
	}

	@GetMapping("/status")
	public ResponseEntity<?> obtenerEstado(@AuthenticationPrincipal Jwt jwt) {
		return ResponseEntity.ok(googleCalendarService.obtenerEstado(jwt.getSubject()));
	}

	@GetMapping("/auth-url")
	public ResponseEntity<?> obtenerUrlAutorizacion(@AuthenticationPrincipal Jwt jwt) {
		try {
			String url = googleCalendarService.generarUrlAutorizacion(jwt.getSubject());
			return ResponseEntity.ok(Map.of("url", url));
		} catch (IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@GetMapping("/callback")
	public ResponseEntity<Void> callback(@RequestParam(required = false) String code,
			@RequestParam(required = false) String state, @RequestParam(required = false) String error) {
		if (error != null) {
			googleCalendarService.descartarEstado(state);
			return redirigir("cancelado");
		}

		try {
			boolean conectado = googleCalendarService.procesarCallback(code, state);
			return redirigir(conectado ? "ok" : "error");
		} catch (RuntimeException e) {
			return redirigir("error");
		}
	}

	@DeleteMapping("/disconnect")
	public ResponseEntity<Void> desconectar(@AuthenticationPrincipal Jwt jwt) {
		googleCalendarService.desconectar(jwt.getSubject());
		return ResponseEntity.noContent().build();
	}

	private ResponseEntity<Void> redirigir(String resultado) {
		return ResponseEntity.status(HttpStatus.FOUND)
				.location(URI.create(frontendRedirectUrl + "?google=" + resultado)).build();
	}
}