package com.kuko.Taekwondo.controller;

import com.kuko.Taekwondo.dto.IntervencionRequestDTO;
import com.kuko.Taekwondo.dto.IntervencionResponseDTO;
import com.kuko.Taekwondo.dto.IntervencionResumenDTO;
import com.kuko.Taekwondo.service.IntervencionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/intervenciones")
public class IntervencionController {

	private final IntervencionService intervencionService;

	public IntervencionController(IntervencionService intervencionService) {
		this.intervencionService = intervencionService;
	}

	@GetMapping
	public ResponseEntity<List<IntervencionResumenDTO>> listar(Authentication authentication) {
		return ResponseEntity.ok(intervencionService.listar(esPsicologa(authentication)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> obtener(@PathVariable Integer id, Authentication authentication) {
		try {
			return ResponseEntity.ok(intervencionService.obtenerPorId(id, esPsicologa(authentication)));
		} catch (AccessDeniedException e) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PostMapping
	public ResponseEntity<?> crear(@RequestBody IntervencionRequestDTO dto, @AuthenticationPrincipal Jwt jwt) {
		try {
			IntervencionResponseDTO creada = intervencionService.crear(dto, jwt.getSubject());
			return ResponseEntity.status(HttpStatus.CREATED).body(creada);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody IntervencionRequestDTO dto) {
		try {
			return ResponseEntity.ok(intervencionService.actualizar(id, dto));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminar(@PathVariable Integer id) {
		try {
			intervencionService.eliminar(id);
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	private boolean esPsicologa(Authentication authentication) {
		if (authentication == null) {
			return false;
		}
		return authentication.getAuthorities().stream().anyMatch(a -> "ROLE_PSICOLOGA".equals(a.getAuthority()));
	}
}