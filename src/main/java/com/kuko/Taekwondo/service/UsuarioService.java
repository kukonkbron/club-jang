package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public Usuario registrarUsuario(Usuario usuario) {
		if (usuario.getDni() == null || usuario.getDni().isBlank()) {
			throw new IllegalArgumentException("Error: El DNI es obligatorio.");
		}
		if (usuario.getNombre() == null || usuario.getNombre().isBlank()) {
			throw new IllegalArgumentException("Error: El nombre es obligatorio.");
		}

		String dniNormalizado = usuario.getDni().trim().toUpperCase();
		usuario.setDni(dniNormalizado);
		usuario.setNombre(usuario.getNombre().trim());

		Optional<Usuario> existente = usuarioRepository.findByDni(dniNormalizado);
		if (existente.isPresent()) {
			throw new IllegalArgumentException("Error: Ya existe un usuario registrado con este DNI.");
		}

		// Sin guion (ej. "11223344C" -> "11223344"); si es NIE conserva la letra
		// inicial
		String dniSinLetra = dniNormalizado.replaceAll("[A-Z]$", "");
		usuario.setPasswordHash(passwordEncoder.encode(dniSinLetra));
		usuario.setDebeCambiarPassword(true);

		return usuarioRepository.save(usuario);
	}

	public Usuario autenticar(String dni, String password) {
		if (dni == null || dni.isBlank() || password == null || password.isEmpty()) {
			throw new BadCredentialsException("DNI o contraseña incorrectos.");
		}

		String dniNormalizado = dni.trim().toUpperCase();
		Usuario usuario = usuarioRepository.findByDni(dniNormalizado)
				.orElseThrow(() -> new BadCredentialsException("DNI o contraseña incorrectos."));

		if (!passwordEncoder.matches(password, usuario.getPasswordHash())) {
			throw new BadCredentialsException("DNI o contraseña incorrectos.");
		}

		return usuario;
	}

	public Usuario cambiarPassword(String dni, String passwordActual, String passwordNueva) {
		if (dni == null || dni.isBlank() || passwordActual == null || passwordActual.isEmpty()) {
			throw new BadCredentialsException("DNI o contraseña actual incorrectos.");
		}

		String dniNormalizado = dni.trim().toUpperCase();
		Usuario usuario = usuarioRepository.findByDni(dniNormalizado)
				.orElseThrow(() -> new BadCredentialsException("DNI o contraseña actual incorrectos."));

		if (!passwordEncoder.matches(passwordActual, usuario.getPasswordHash())) {
			throw new BadCredentialsException("DNI o contraseña actual incorrectos.");
		}

		if (passwordNueva == null || passwordNueva.length() < 8) {
			throw new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres.");
		}

		if (passwordEncoder.matches(passwordNueva, usuario.getPasswordHash())) {
			throw new IllegalArgumentException("La nueva contraseña no puede ser igual a la actual.");
		}

		usuario.setPasswordHash(passwordEncoder.encode(passwordNueva));
		usuario.setDebeCambiarPassword(false);

		return usuarioRepository.save(usuario);
	}

	public Usuario obtenerPorDni(String dni) {
		return usuarioRepository.findByDni(dni.trim().toUpperCase())
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado con DNI: " + dni));
	}
}