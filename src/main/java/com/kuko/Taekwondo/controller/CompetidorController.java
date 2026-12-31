package com.kuko.Taekwondo.controller;

import com.kuko.Taekwondo.dto.CarpetaRequestDTO;
import com.kuko.Taekwondo.dto.CarpetaResponseDTO;
import com.kuko.Taekwondo.dto.CompetidorRequestDTO;
import com.kuko.Taekwondo.dto.CompetidorResponseDTO;
import com.kuko.Taekwondo.model.Carpeta;
import com.kuko.Taekwondo.model.Competidor;
import com.kuko.Taekwondo.service.CompetidorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/competidores")
public class CompetidorController {

	private final CompetidorService competidorService;

	public CompetidorController(CompetidorService competidorService) {
		this.competidorService = competidorService;
	}

	@GetMapping
	public ResponseEntity<List<CompetidorResponseDTO>> listar() {
		List<CompetidorResponseDTO> respuesta = competidorService.listarTodos().stream().map(CompetidorResponseDTO::new)
				.toList();
		return ResponseEntity.ok(respuesta);
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> obtener(@PathVariable Integer id) {
		try {
			Competidor competidor = competidorService.obtenerPorId(id);
			return ResponseEntity.ok(new CompetidorResponseDTO(competidor));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PostMapping
	public ResponseEntity<?> crear(@RequestBody CompetidorRequestDTO dto) {
		try {
			Competidor creado = competidorService.crear(dto);
			return ResponseEntity.status(HttpStatus.CREATED).body(new CompetidorResponseDTO(creado));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody CompetidorRequestDTO dto) {
		try {
			Competidor actualizado = competidorService.actualizar(id, dto);
			return ResponseEntity.ok(new CompetidorResponseDTO(actualizado));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminar(@PathVariable Integer id) {
		try {
			competidorService.eliminar(id);
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@GetMapping("/{id}/carpetas")
	public ResponseEntity<?> listarCarpetas(@PathVariable Integer id, Authentication authentication) {
		try {
			List<CarpetaResponseDTO> carpetas = competidorService.listarCarpetas(id, esPsicologa(authentication))
					.stream().map(CarpetaResponseDTO::new).toList();
			return ResponseEntity.ok(carpetas);
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PostMapping("/{id}/carpetas")
	public ResponseEntity<?> crearCarpeta(@PathVariable Integer id, @RequestBody CarpetaRequestDTO dto) {
		try {
			Carpeta creada = competidorService.crearCarpetaPersonalizada(id, dto);
			return ResponseEntity.status(HttpStatus.CREATED).body(new CarpetaResponseDTO(creada));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	private boolean esPsicologa(Authentication authentication) {
		if (authentication == null) {
			return false;
		}
		return authentication.getAuthorities().stream().anyMatch(a -> "ROLE_PSICOLOGA".equals(a.getAuthority()));
	}
}