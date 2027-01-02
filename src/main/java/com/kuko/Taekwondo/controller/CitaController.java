package com.kuko.Taekwondo.controller;

import com.kuko.Taekwondo.dto.CitaRequestDTO;
import com.kuko.Taekwondo.dto.CitaResponseDTO;
import com.kuko.Taekwondo.service.CitaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

	private final CitaService citaService;

	public CitaController(CitaService citaService) {
		this.citaService = citaService;
	}

	@GetMapping
	public ResponseEntity<?> listar(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
		try {
			return ResponseEntity.ok(citaService.listar(inicio, fin));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@GetMapping("/competidor/{idCompetidor}")
	public ResponseEntity<?> listarPorCompetidor(@PathVariable Integer idCompetidor) {
		try {
			return ResponseEntity.ok(citaService.listarPorCompetidor(idCompetidor));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> obtener(@PathVariable Integer id) {
		try {
			return ResponseEntity.ok(citaService.obtenerPorId(id));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PostMapping
	public ResponseEntity<?> crear(@RequestBody CitaRequestDTO dto, @AuthenticationPrincipal Jwt jwt) {
		try {
			CitaResponseDTO creada = citaService.crear(dto, jwt.getSubject());
			return ResponseEntity.status(HttpStatus.CREATED).body(creada);
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody CitaRequestDTO dto,
			@AuthenticationPrincipal Jwt jwt) {
		try {
			return ResponseEntity.ok(citaService.actualizar(id, dto, jwt.getSubject()));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminar(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
		try {
			citaService.eliminar(id, jwt.getSubject());
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PostMapping("/sincronizar-google")
	public ResponseEntity<?> sincronizarGoogle(@AuthenticationPrincipal Jwt jwt) {
		try {
			return ResponseEntity.ok(citaService.sincronizarPendientes(jwt.getSubject()));
		} catch (IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}
}