package com.kuko.Taekwondo.config;

import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

public class CambioPasswordObligatorioFilter extends OncePerRequestFilter {

	private static final Set<String> RUTAS_PERMITIDAS = Set.of("/api/usuarios/login", "/api/usuarios/cambiar-password",
			"/api/usuarios/me", "/api/google-calendar/callback");

	private final UsuarioRepository usuarioRepository;

	public CambioPasswordObligatorioFilter(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Jwt jwt) {
			String ruta = request.getServletPath();
			if (RUTAS_PERMITIDAS.contains(ruta)) {
				filterChain.doFilter(request, response);
				return;
			}

			String dni = jwt.getSubject();
			Optional<Usuario> usuarioOpt = usuarioRepository.findByDni(dni);

			if (usuarioOpt.isEmpty()) {
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.setContentType("text/plain;charset=UTF-8");
				response.getWriter().write("Usuario no válido o eliminado.");
				return;
			}

			if (usuarioOpt.get().isDebeCambiarPassword()) {
				response.setStatus(HttpServletResponse.SC_FORBIDDEN);
				response.setContentType("text/plain;charset=UTF-8");
				response.getWriter().write("Debes cambiar tu contraseña antes de acceder a la aplicación.");
				return;
			}
		}

		filterChain.doFilter(request, response);
	}

}