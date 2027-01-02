package com.kuko.Taekwondo.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kuko.Taekwondo.dto.CarpetaRequestDTO;
import com.kuko.Taekwondo.dto.CarpetaResponseDTO;
import com.kuko.Taekwondo.dto.ContenidoCarpetaRequestDTO;
import com.kuko.Taekwondo.dto.ContenidoCarpetaResponseDTO;
import com.kuko.Taekwondo.dto.DocumentoResponseDTO;
import com.kuko.Taekwondo.model.Carpeta;
import com.kuko.Taekwondo.model.Documento;
import com.kuko.Taekwondo.service.CarpetaService;
import com.kuko.Taekwondo.service.CarpetaService.DocumentoDescarga;

@RestController
@RequestMapping("/api/carpetas")
public class CarpetaController {

	private final CarpetaService carpetaService;

	public CarpetaController(CarpetaService carpetaService) {
		this.carpetaService = carpetaService;
	}

	@GetMapping("/principales")
	public ResponseEntity<List<CarpetaResponseDTO>> listarPrincipales(Authentication authentication) {
		List<CarpetaResponseDTO> respuesta = carpetaService.listarCarpetasPrincipales(esPsicologa(authentication))
				.stream().map(CarpetaResponseDTO::new).toList();
		return ResponseEntity.ok(respuesta);
	}

	@PostMapping("/principales")
	public ResponseEntity<?> crearPrincipal(@RequestBody CarpetaRequestDTO dto) {
		try {
			Carpeta creada = carpetaService.crearCarpetaPrincipal(dto);
			return ResponseEntity.status(HttpStatus.CREATED).body(new CarpetaResponseDTO(creada));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody CarpetaRequestDTO dto) {
		try {
			Carpeta actualizada = carpetaService.actualizarCarpeta(id, dto);
			return ResponseEntity.ok(new CarpetaResponseDTO(actualizada));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminar(@PathVariable Integer id) {
		try {
			carpetaService.eliminarCarpeta(id);
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		}
	}

	@GetMapping("/{id}/contenido")
	public ResponseEntity<?> listarContenido(@PathVariable Integer id, Authentication authentication) {
		try {
			return ResponseEntity.ok(carpetaService.listarContenidos(id, esPsicologa(authentication)));
		} catch (AccessDeniedException e) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		}
	}

	@PostMapping("/{id}/contenido")
	public ResponseEntity<?> crearContenido(@PathVariable Integer id, @RequestBody ContenidoCarpetaRequestDTO dto,
			@AuthenticationPrincipal Jwt jwt) {
		try {
			ContenidoCarpetaResponseDTO creada = carpetaService.crearContenido(id, dto, jwt.getSubject());
			return ResponseEntity.status(HttpStatus.CREATED).body(creada);
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalStateException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@PutMapping("/contenido/{idContenido}")
	public ResponseEntity<?> actualizarContenido(@PathVariable Integer idContenido,
			@RequestBody ContenidoCarpetaRequestDTO dto) {
		try {
			return ResponseEntity.ok(carpetaService.actualizarContenido(idContenido, dto));
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@DeleteMapping("/contenido/{idContenido}")
	public ResponseEntity<?> eliminarContenido(@PathVariable Integer idContenido) {
		try {
			carpetaService.eliminarContenido(idContenido);
			return ResponseEntity.noContent().build();
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PostMapping(value = "/contenido/{idContenido}/documentos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> subirDocumento(@PathVariable Integer idContenido,
			@RequestParam("archivo") MultipartFile archivo) {
		try {
			DocumentoResponseDTO doc = carpetaService.subirDocumento(idContenido, archivo);
			return ResponseEntity.status(HttpStatus.CREATED).body(doc);
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@GetMapping("/documentos/{idDocumento}/descargar")
	public ResponseEntity<?> descargarDocumento(@PathVariable Integer idDocumento, Authentication authentication) {
		try {
			DocumentoDescarga descarga = carpetaService.cargarDocumento(idDocumento, esPsicologa(authentication));
			Documento doc = descarga.documento();
			Resource recurso = descarga.recurso();

			MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
			if (doc.getTipoMime() != null && !doc.getTipoMime().isBlank()) {
				try {
					mediaType = MediaType.parseMediaType(doc.getTipoMime());
				} catch (InvalidMediaTypeException ignored) {
					mediaType = MediaType.APPLICATION_OCTET_STREAM;
				}
			}

			ContentDisposition disposition = ContentDisposition.attachment()
					.filename(doc.getNombreOriginal(), StandardCharsets.UTF_8).build();

			return ResponseEntity.ok().contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
					.header("X-Content-Type-Options", "nosniff").body(recurso);
		} catch (AccessDeniedException e) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
		} catch (NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@DeleteMapping("/documentos/{idDocumento}")
	public ResponseEntity<?> eliminarDocumento(@PathVariable Integer idDocumento) {
		try {
			carpetaService.eliminarDocumento(idDocumento);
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