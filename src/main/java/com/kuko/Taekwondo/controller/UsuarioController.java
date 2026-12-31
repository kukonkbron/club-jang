package com.kuko.Taekwondo.controller;

import com.kuko.Taekwondo.dto.AuthResponseDTO;
import com.kuko.Taekwondo.dto.CambiarPasswordDTO;
import com.kuko.Taekwondo.dto.LoginDTO;
import com.kuko.Taekwondo.dto.RegistroUsuarioDTO;
import com.kuko.Taekwondo.dto.UsuarioResponseDTO;
import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.service.JwtService;
import com.kuko.Taekwondo.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final UsuarioService usuarioService;
	private final JwtService jwtService;

	public UsuarioController(UsuarioService usuarioService, JwtService jwtService) {
		this.usuarioService = usuarioService;
		this.jwtService = jwtService;
	}

	@PostMapping("/registro")
	public ResponseEntity<?> registrar(@RequestBody RegistroUsuarioDTO dto) {
		try {
			Usuario nuevoUsuario = new Usuario();
			nuevoUsuario.setDni(dto.getDni());
			nuevoUsuario.setNombre(dto.getNombre());
			nuevoUsuario.setApellidos(dto.getApellidos());
			nuevoUsuario.setRol(dto.getRol());

			Usuario guardado = usuarioService.registrarUsuario(nuevoUsuario);
			return ResponseEntity.status(HttpStatus.CREATED).body(new UsuarioResponseDTO(guardado));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
		try {
			Usuario usuario = usuarioService.autenticar(dto.getDni(), dto.getPassword());
			String token = jwtService.generarToken(usuario);
			return ResponseEntity.ok(new AuthResponseDTO(token, new UsuarioResponseDTO(usuario)));
		} catch (BadCredentialsException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
		}
	}

	@PostMapping("/cambiar-password")
	public ResponseEntity<?> cambiarPassword(@AuthenticationPrincipal Jwt jwt, @RequestBody CambiarPasswordDTO dto) {
		try {
			Usuario actualizado = usuarioService.cambiarPassword(jwt.getSubject(), dto.getPasswordActual(),
					dto.getPasswordNueva());
			String nuevoToken = jwtService.generarToken(actualizado);
			return ResponseEntity.ok(new AuthResponseDTO(nuevoToken, new UsuarioResponseDTO(actualizado)));
		} catch (BadCredentialsException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

	@GetMapping("/me")
	public ResponseEntity<?> miPerfil(@AuthenticationPrincipal Jwt jwt) {
		try {
			Usuario usuario = usuarioService.obtenerPorDni(jwt.getSubject());
			return ResponseEntity.ok(new UsuarioResponseDTO(usuario));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
}