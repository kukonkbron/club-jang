package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.dto.CitaRequestDTO;
import com.kuko.Taekwondo.dto.CitaResponseDTO;
import com.kuko.Taekwondo.model.Cita;
import com.kuko.Taekwondo.model.Competidor;
import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.CitaRepository;
import com.kuko.Taekwondo.repository.CompetidorRepository;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class CitaService {

	private final CitaRepository citaRepository;
	private final CompetidorRepository competidorRepository;
	private final UsuarioRepository usuarioRepository;
	private final GoogleCalendarService googleCalendarService;

	public CitaService(CitaRepository citaRepository, CompetidorRepository competidorRepository,
			UsuarioRepository usuarioRepository, GoogleCalendarService googleCalendarService) {
		this.citaRepository = citaRepository;
		this.competidorRepository = competidorRepository;
		this.usuarioRepository = usuarioRepository;
		this.googleCalendarService = googleCalendarService;
	}

	@Transactional(readOnly = true)
	public List<CitaResponseDTO> listar(LocalDateTime inicio, LocalDateTime fin) {
		if ((inicio == null) != (fin == null)) {
			throw new IllegalArgumentException("Debes indicar tanto la fecha de inicio como la de fin para filtrar.");
		}

		List<Cita> citas;
		if (inicio != null) {
			if (fin.isBefore(inicio)) {
				throw new IllegalArgumentException("La fecha de fin del filtro no puede ser anterior a la de inicio.");
			}
			citas = citaRepository.findByFechaInicioBetweenOrderByFechaInicioAsc(inicio, fin);
		} else {
			citas = citaRepository.findAllByOrderByFechaInicioAsc();
		}

		return citas.stream().map(CitaResponseDTO::new).toList();
	}

	@Transactional(readOnly = true)
	public List<CitaResponseDTO> listarPorCompetidor(Integer idCompetidor) {
		if (!competidorRepository.existsById(idCompetidor)) {
			throw new NoSuchElementException("Competidor no encontrado con id: " + idCompetidor);
		}

		return citaRepository.findByCompetidorIdOrderByFechaInicioAsc(idCompetidor).stream().map(CitaResponseDTO::new)
				.toList();
	}

	@Transactional(readOnly = true)
	public CitaResponseDTO obtenerPorId(Integer id) {
		return new CitaResponseDTO(buscarOError(id));
	}

	@Transactional
	public CitaResponseDTO crear(CitaRequestDTO dto, String dniUsuario) {
		validarCita(dto);

		Competidor competidor = buscarCompetidorOpcional(dto.getCompetidorId());
		Usuario autor = usuarioRepository.findByDni(dniUsuario).orElse(null);

		Cita cita = new Cita();
		cita.setCompetidor(competidor);
		cita.setUsuario(autor);
		aplicarDatos(cita, dto);

		Cita guardada = citaRepository.save(cita);
		Optional<String> eventId = googleCalendarService.crearEvento(dniUsuario, guardada);
		if (eventId.isPresent()) {
			guardada.setGoogleEventId(eventId.get());
			guardada = citaRepository.save(guardada);
		}

		return new CitaResponseDTO(guardada);
	}

	@Transactional
	public CitaResponseDTO actualizar(Integer id, CitaRequestDTO dto, String dniUsuario) {
		validarCita(dto);

		Cita existente = buscarOError(id);
		existente.setCompetidor(buscarCompetidorOpcional(dto.getCompetidorId()));
		aplicarDatos(existente, dto);

		Cita guardada = citaRepository.save(existente);
		Optional<String> eventId = googleCalendarService.actualizarEvento(dniUsuario, guardada);
		if (eventId.isPresent() && !eventId.get().equals(guardada.getGoogleEventId())) {
			guardada.setGoogleEventId(eventId.get());
			guardada = citaRepository.save(guardada);
		}

		return new CitaResponseDTO(guardada);
	}

	@Transactional
	public void eliminar(Integer id, String dniUsuario) {
		Cita existente = buscarOError(id);
		String googleEventId = existente.getGoogleEventId();
		citaRepository.delete(existente);
		citaRepository.flush();
		googleCalendarService.eliminarEvento(dniUsuario, googleEventId);
	}

	@Transactional
	public Map<String, Integer> sincronizarPendientes(String dniUsuario) {
		if (!googleCalendarService.estaConectado(dniUsuario)) {
			throw new IllegalStateException("Conecta primero tu cuenta de Google Calendar.");
		}

		List<Cita> pendientes = citaRepository.findByGoogleEventIdIsNullOrderByFechaInicioAsc();
		int sincronizadas = 0;
		int errores = 0;

		for (Cita cita : pendientes) {
			Optional<String> eventId = googleCalendarService.crearEvento(dniUsuario, cita);
			if (eventId.isPresent()) {
				cita.setGoogleEventId(eventId.get());
				citaRepository.save(cita);
				sincronizadas++;
			} else {
				errores++;
			}
		}

		return Map.of("sincronizadas", sincronizadas, "errores", errores);
	}

	private Cita buscarOError(Integer id) {
		return citaRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Cita no encontrada con id: " + id));
	}

	private Competidor buscarCompetidorOpcional(Integer idCompetidor) {
		if (idCompetidor == null) {
			return null;
		}
		return competidorRepository.findById(idCompetidor)
				.orElseThrow(() -> new NoSuchElementException("Competidor no encontrado con id: " + idCompetidor));
	}

	private void validarCita(CitaRequestDTO dto) {
		if (dto.getFechaInicio() == null || dto.getFechaFin() == null) {
			throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias.");
		}
		if (!dto.getFechaFin().isAfter(dto.getFechaInicio())) {
			throw new IllegalArgumentException("La fecha de fin debe ser posterior a la de inicio.");
		}
		if (dto.getTipoCita() != null && dto.getTipoCita().trim().length() > 50) {
			throw new IllegalArgumentException("El tipo de cita no puede superar los 50 caracteres.");
		}
	}

	private void aplicarDatos(Cita cita, CitaRequestDTO dto) {
		cita.setFechaInicio(dto.getFechaInicio());
		cita.setFechaFin(dto.getFechaFin());
		cita.setTipoCita(limpiarTextoOpcional(dto.getTipoCita()));
	}

	private String limpiarTextoOpcional(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		return valor.trim();
	}
}