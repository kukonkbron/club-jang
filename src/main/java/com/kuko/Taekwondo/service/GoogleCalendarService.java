package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.model.Cita;
import com.kuko.Taekwondo.model.GoogleCalendarToken;
import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.GoogleCalendarTokenRepository;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GoogleCalendarService {

	private static final String AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";
	private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
	private static final String REVOKE_URL = "https://oauth2.googleapis.com/revoke";
	private static final String EVENTS_URL = "https://www.googleapis.com/calendar/v3/calendars/primary/events";
	private static final String SCOPE = "https://www.googleapis.com/auth/calendar.events";

	private record EstadoOAuth(String dniUsuario, Instant expiraEn) {
	}

	private final GoogleCalendarTokenRepository tokenRepository;
	private final UsuarioRepository usuarioRepository;
	private final RestTemplate restTemplate;
	private final ConcurrentHashMap<String, EstadoOAuth> estadosPendientes;
	private final SecureRandom secureRandom;

	private final String clientId;
	private final String clientSecret;
	private final String redirectUri;
	private final ZoneId zonaHoraria;

	public GoogleCalendarService(GoogleCalendarTokenRepository tokenRepository, UsuarioRepository usuarioRepository,
			@Value("${google.calendar.client-id:}") String clientId,
			@Value("${google.calendar.client-secret:}") String clientSecret,
			@Value("${google.calendar.redirect-uri:http://localhost:8080/api/google-calendar/callback}") String redirectUri,
			@Value("${google.calendar.timezone:Europe/Madrid}") String timezone) {
		this.tokenRepository = tokenRepository;
		this.usuarioRepository = usuarioRepository;
		this.restTemplate = new RestTemplate();
		this.estadosPendientes = new ConcurrentHashMap<>();
		this.secureRandom = new SecureRandom();
		this.clientId = clientId != null ? clientId.trim() : "";
		this.clientSecret = clientSecret != null ? clientSecret.trim() : "";
		this.redirectUri = redirectUri != null ? redirectUri.trim() : "";
		this.zonaHoraria = ZoneId.of(timezone);
	}

	public boolean estaConfigurado() {
		return !clientId.isBlank() && !clientSecret.isBlank();
	}

	@Transactional(readOnly = true)
	public boolean estaConectado(String dniUsuario) {
		return tokenRepository.findByUsuarioDni(dniUsuario).isPresent();
	}

	@Transactional(readOnly = true)
	public Map<String, Object> obtenerEstado(String dniUsuario) {
		Map<String, Object> estado = new HashMap<>();
		estado.put("configurado", estaConfigurado());

		Optional<GoogleCalendarToken> tokenOpt = tokenRepository.findByUsuarioDni(dniUsuario);
		estado.put("conectado", tokenOpt.isPresent());
		estado.put("ultimaActualizacion", tokenOpt.map(GoogleCalendarToken::getUpdatedAt).orElse(null));
		return estado;
	}

	public String generarUrlAutorizacion(String dniUsuario) {
		if (!estaConfigurado()) {
			throw new IllegalStateException(
					"Faltan las credenciales de Google Calendar en application-local.properties.");
		}

		limpiarEstadosExpirados();

		byte[] bytes = new byte[32];
		secureRandom.nextBytes(bytes);
		String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		estadosPendientes.put(state, new EstadoOAuth(dniUsuario, Instant.now().plusSeconds(600)));

		return UriComponentsBuilder.fromUriString(AUTH_URL).queryParam("client_id", clientId)
				.queryParam("redirect_uri", redirectUri).queryParam("response_type", "code").queryParam("scope", SCOPE)
				.queryParam("access_type", "offline").queryParam("prompt", "consent").queryParam("state", state).build()
				.encode().toUriString();
	}

	public void descartarEstado(String state) {
		if (state != null && !state.isBlank()) {
			estadosPendientes.remove(state);
		}
	}

	@Transactional
	public boolean procesarCallback(String code, String state) {
		if (!estaConfigurado() || code == null || code.isBlank() || state == null || state.isBlank()) {
			return false;
		}

		EstadoOAuth estado = estadosPendientes.remove(state);
		if (estado == null || estado.expiraEn().isBefore(Instant.now())) {
			return false;
		}

		Usuario usuario = usuarioRepository.findByDni(estado.dniUsuario())
				.orElseThrow(() -> new NoSuchElementException("Usuario no encontrado."));

		MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
		params.add("code", code);
		params.add("client_id", clientId);
		params.add("client_secret", clientSecret);
		params.add("redirect_uri", redirectUri);
		params.add("grant_type", "authorization_code");

		Map<?, ?> tokenData = pedirToken(params);
		if (tokenData == null || !tokenData.containsKey("access_token")) {
			return false;
		}

		String accessToken = String.valueOf(tokenData.get("access_token"));
		String refreshToken = tokenData.get("refresh_token") != null ? String.valueOf(tokenData.get("refresh_token"))
				: null;
		long expiresIn = extraerSegundosExpiracion(tokenData.get("expires_in"));

		GoogleCalendarToken entidad = tokenRepository.findByUsuarioDni(estado.dniUsuario()).orElseGet(() -> {
			GoogleCalendarToken nuevo = new GoogleCalendarToken();
			nuevo.setUsuario(usuario);
			return nuevo;
		});

		entidad.setAccessToken(accessToken);
		if (refreshToken != null && !refreshToken.isBlank()) {
			entidad.setRefreshToken(refreshToken);
		}
		entidad.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
		tokenRepository.save(entidad);
		return true;
	}

	@Transactional
	public void desconectar(String dniUsuario) {
		Optional<GoogleCalendarToken> tokenOpt = tokenRepository.findByUsuarioDni(dniUsuario);
		if (tokenOpt.isPresent()) {
			GoogleCalendarToken token = tokenOpt.get();
			String tokenARevocar = (token.getRefreshToken() != null && !token.getRefreshToken().isBlank())
					? token.getRefreshToken()
					: token.getAccessToken();
			revocarToken(tokenARevocar);
			tokenRepository.deleteByUsuarioDni(dniUsuario);
		}
	}

	@Transactional
	@SuppressWarnings("rawtypes")
	public Optional<String> crearEvento(String dniUsuario, Cita cita) {
		Optional<String> accessTokenOpt = obtenerAccessTokenValido(dniUsuario);
		if (accessTokenOpt.isEmpty()) {
			return Optional.empty();
		}

		HttpHeaders headers = construirCabecerasBearer(accessTokenOpt.get());
		var request = new HttpEntity<>(construirCuerpoEvento(cita), headers);

		try {
			ResponseEntity<?> response = restTemplate.exchange(EVENTS_URL, HttpMethod.POST, request, Map.class);
			if (response.getBody() instanceof Map<?, ?> body && body.get("id") != null) {
				return Optional.of(String.valueOf(body.get("id")));
			}
			return Optional.empty();
		} catch (RestClientException e) {
			return Optional.empty();
		}
	}

	@Transactional
	public Optional<String> actualizarEvento(String dniUsuario, Cita cita) {
		if (cita.getGoogleEventId() == null || cita.getGoogleEventId().isBlank()) {
			return crearEvento(dniUsuario, cita);
		}

		Optional<String> accessTokenOpt = obtenerAccessTokenValido(dniUsuario);
		if (accessTokenOpt.isEmpty()) {
			return Optional.of(cita.getGoogleEventId());
		}

		HttpHeaders headers = construirCabecerasBearer(accessTokenOpt.get());
		HttpEntity<Object> request = new HttpEntity<>(construirCuerpoEvento(cita), headers);

		try {
			restTemplate.exchange(EVENTS_URL + "/" + cita.getGoogleEventId(), HttpMethod.PUT, request, Void.class);
			return Optional.of(cita.getGoogleEventId());
		} catch (HttpClientErrorException e) {
			if (e.getStatusCode() == HttpStatus.NOT_FOUND || e.getStatusCode() == HttpStatus.GONE) {
				return crearEvento(dniUsuario, cita);
			}
			return Optional.of(cita.getGoogleEventId());
		} catch (RestClientException e) {
			return Optional.of(cita.getGoogleEventId());
		}
	}

	@Transactional
	public void eliminarEvento(String dniUsuario, String googleEventId) {
		if (googleEventId == null || googleEventId.isBlank()) {
			return;
		}

		Optional<String> accessTokenOpt = obtenerAccessTokenValido(dniUsuario);
		if (accessTokenOpt.isEmpty()) {
			return;
		}

		HttpEntity<Void> request = new HttpEntity<>(construirCabecerasBearer(accessTokenOpt.get()));
		try {
			restTemplate.exchange(EVENTS_URL + "/" + googleEventId, HttpMethod.DELETE, request, Void.class);
		} catch (RestClientException ignored) {
		}
	}

	@SuppressWarnings("rawtypes")
	private Optional<String> obtenerAccessTokenValido(String dniUsuario) {
		if (!estaConfigurado()) {
			return Optional.empty();
		}

		Optional<GoogleCalendarToken> tokenOpt = tokenRepository.findByUsuarioDni(dniUsuario);
		if (tokenOpt.isEmpty()) {
			return Optional.empty();
		}

		GoogleCalendarToken token = tokenOpt.get();
		if (token.getExpiresAt().isAfter(LocalDateTime.now().plusSeconds(60))) {
			return Optional.of(token.getAccessToken());
		}

		if (token.getRefreshToken() == null || token.getRefreshToken().isBlank()) {
			tokenRepository.deleteByUsuarioDni(dniUsuario);
			return Optional.empty();
		}

		MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
		params.add("refresh_token", token.getRefreshToken());
		params.add("client_id", clientId);
		params.add("client_secret", clientSecret);
		params.add("grant_type", "refresh_token");

		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

			ResponseEntity<?> response = restTemplate.exchange(TOKEN_URL, HttpMethod.POST, request, Map.class);

			if (!(response.getBody() instanceof Map<?, ?> body)) {
				return Optional.empty();
			}
			if (body.get("access_token") == null) {
				return Optional.empty();
			}

			String nuevoAccess = String.valueOf(body.get("access_token"));
			long expiresIn = extraerSegundosExpiracion(body.get("expires_in"));
			token.setAccessToken(nuevoAccess);
			if (body.get("refresh_token") != null) {
				token.setRefreshToken(String.valueOf(body.get("refresh_token")));
			}
			token.setExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
			tokenRepository.save(token);
			return Optional.of(nuevoAccess);
		} catch (HttpClientErrorException e) {
			if (e.getStatusCode() == HttpStatus.BAD_REQUEST || e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
				tokenRepository.deleteByUsuarioDni(dniUsuario);
			}
			return Optional.empty();
		} catch (RestClientException e) {
			return Optional.empty();
		}
	}

	private Map<?, ?> pedirToken(MultiValueMap<String, String> params) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
			ResponseEntity<?> response = restTemplate.exchange(TOKEN_URL, HttpMethod.POST, request, Map.class);
			if (response.getBody() instanceof Map<?, ?> body) {
				return body;
			}
			return null;
		} catch (RestClientException e) {
			return null;
		}
	}

	private void revocarToken(String token) {
		if (token == null || token.isBlank()) {
			return;
		}
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
			params.add("token", token);
			restTemplate.postForEntity(REVOKE_URL, new HttpEntity<>(params, headers), String.class);
		} catch (RestClientException ignored) {
		}
	}

	private HttpHeaders construirCabecerasBearer(String accessToken) {
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		headers.setContentType(MediaType.APPLICATION_JSON);
		return headers;
	}

	private Map<String, Object> construirCuerpoEvento(Cita cita) {
		String titulo = (cita.getTipoCita() != null && !cita.getTipoCita().isBlank()) ? cita.getTipoCita()
				: "Cita Club Jang";
		if (cita.getCompetidor() != null) {
			titulo = titulo + " - " + cita.getCompetidor().getNombre();
		}

		StringBuilder descripcion = new StringBuilder("Cita registrada desde Club Jang.");
		if (cita.getCompetidor() != null) {
			descripcion.append("\nCompetidor: ").append(cita.getCompetidor().getNombre());
		}
		if (cita.getTipoCita() != null && !cita.getTipoCita().isBlank()) {
			descripcion.append("\nTipo: ").append(cita.getTipoCita());
		}

		ZonedDateTime inicio = cita.getFechaInicio().atZone(zonaHoraria);
		ZonedDateTime fin = cita.getFechaFin().atZone(zonaHoraria);

		Map<String, Object> start = Map.of("dateTime", inicio.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
				"timeZone", zonaHoraria.getId());
		Map<String, Object> end = Map.of("dateTime", fin.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), "timeZone",
				zonaHoraria.getId());

		return Map.of("summary", titulo, "description", descripcion.toString(), "start", start, "end", end);
	}

	private long extraerSegundosExpiracion(Object valor) {
		if (valor instanceof Number n) {
			return n.longValue();
		}
		return 3600L;
	}

	private void limpiarEstadosExpirados() {
		Instant ahora = Instant.now();
		estadosPendientes.entrySet().removeIf(entry -> entry.getValue().expiraEn().isBefore(ahora));
	}
}