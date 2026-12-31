package com.kuko.Taekwondo.controller;

import com.kuko.Taekwondo.dto.EvolucionIntervencionRequestDTO;
import com.kuko.Taekwondo.dto.EvolucionIntervencionResponseDTO;
import com.kuko.Taekwondo.dto.EvolucionVerificacionDTO;
import com.kuko.Taekwondo.dto.PlanificacionResumenDTO;
import com.kuko.Taekwondo.service.EvolucionIntervencionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/evoluciones")
public class EvolucionIntervencionController {

	private final EvolucionIntervencionService evolucionService;

	public EvolucionIntervencionController(EvolucionIntervencionService evolucionService) {
		this.evolucionService = evolucionService;
	}

	@GetMapping
	public ResponseEntity<PlanificacionResumenDTO> listarGlobal(Authentication authentication) {
		return ResponseEntity.ok(evolucionService.listarPlanificacionGlobal(esPsicologa(authentication)));
	}

	@GetMapping("/competidor/{idCompetidor}")
	public ResponseEntity<?> listarPorCompetidor(@PathVariable Integer idCompetidor, Authentication authentication) {
		try {
			return ResponseEntity.ok(evolucionService.listarPorCompetidor(idCompetidor, esPsicologa(authentication)));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> obtener(@PathVariable Integer id, Authentication authentication) {
		try {
			return ResponseEntity.ok(evolucionService.obtenerPorId(id, esPsicologa(authentication)));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PostMapping
	public ResponseEntity<?> crear(@RequestBody EvolucionIntervencionRequestDTO dto, @AuthenticationPrincipal Jwt jwt) {
		try {
			EvolucionIntervencionResponseDTO creada = evolucionService.crear(dto, jwt.getSubject());
			return ResponseEntity.status(HttpStatus.CREATED).body(creada);
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody EvolucionIntervencionRequestDTO dto) {
		try {
			return ResponseEntity.ok(evolucionService.actualizar(id, dto));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@PatchMapping("/{id}/verificacion")
	public ResponseEntity<?> actualizarVerificacion(@PathVariable Integer id,
			@RequestBody EvolucionVerificacionDTO dto) {
		try {
			return ResponseEntity.ok(evolucionService.actualizarVerificacion(id, dto));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminar(@PathVariable Integer id) {
		try {
			evolucionService.eliminar(id);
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