package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.dto.EvolucionIntervencionRequestDTO;
import com.kuko.Taekwondo.dto.EvolucionIntervencionResponseDTO;
import com.kuko.Taekwondo.dto.EvolucionVerificacionDTO;
import com.kuko.Taekwondo.dto.PlanificacionResumenDTO;
import com.kuko.Taekwondo.model.Competidor;
import com.kuko.Taekwondo.model.EvolucionIntervencion;
import com.kuko.Taekwondo.model.Intervencion;
import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.CompetidorRepository;
import com.kuko.Taekwondo.repository.EvolucionIntervencionRepository;
import com.kuko.Taekwondo.repository.IntervencionRepository;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EvolucionIntervencionService {

	private final EvolucionIntervencionRepository evolucionRepository;
	private final CompetidorRepository competidorRepository;
	private final IntervencionRepository intervencionRepository;
	private final UsuarioRepository usuarioRepository;

	public EvolucionIntervencionService(EvolucionIntervencionRepository evolucionRepository,
			CompetidorRepository competidorRepository, IntervencionRepository intervencionRepository,
			UsuarioRepository usuarioRepository) {
		this.evolucionRepository = evolucionRepository;
		this.competidorRepository = competidorRepository;
		this.intervencionRepository = intervencionRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Transactional(readOnly = true)
	public PlanificacionResumenDTO listarPlanificacionGlobal(boolean esPsicologa) {
		List<EvolucionIntervencionResponseDTO> lista = evolucionRepository.findAllByOrderByFechaDescIdDesc().stream()
				.map(evo -> new EvolucionIntervencionResponseDTO(evo, esPsicologa)).toList();
		return new PlanificacionResumenDTO(lista);
	}

	@Transactional(readOnly = true)
	public PlanificacionResumenDTO listarPorCompetidor(Integer idCompetidor, boolean esPsicologa) {
		if (!competidorRepository.existsById(idCompetidor)) {
			throw new NoSuchElementException("Competidor no encontrado con id: " + idCompetidor);
		}

		List<EvolucionIntervencionResponseDTO> lista = evolucionRepository
				.findByCompetidorIdOrderByFechaDesc(idCompetidor).stream()
				.map(evo -> new EvolucionIntervencionResponseDTO(evo, esPsicologa)).toList();
		return new PlanificacionResumenDTO(lista);
	}

	@Transactional(readOnly = true)
	public EvolucionIntervencionResponseDTO obtenerPorId(Integer id, boolean esPsicologa) {
		return new EvolucionIntervencionResponseDTO(buscarOError(id), esPsicologa);
	}

	@Transactional
	public EvolucionIntervencionResponseDTO crear(EvolucionIntervencionRequestDTO dto, String dniUsuario) {
		validarDatosObligatorios(dto);

		Competidor competidor = buscarCompetidor(dto.getCompetidorId());
		Intervencion intervencion = buscarIntervencionOpcional(dto.getIntervencionId());
		Usuario autor = usuarioRepository.findByDni(dniUsuario).orElse(null);

		EvolucionIntervencion evo = new EvolucionIntervencion();
		evo.setCompetidor(competidor);
		evo.setIntervencion(intervencion);
		evo.setUsuario(autor);
		aplicarTextosYFecha(evo, dto);
		evo.setEntrevistasVerificado(Boolean.TRUE.equals(dto.getEntrevistasVerificado()));
		evo.setIntervencionVerificada(Boolean.TRUE.equals(dto.getIntervencionVerificada()));
		evo.setResultadoVerificado(Boolean.TRUE.equals(dto.getResultadoVerificado()));

		return new EvolucionIntervencionResponseDTO(evolucionRepository.save(evo), true);
	}

	@Transactional
	public EvolucionIntervencionResponseDTO actualizar(Integer id, EvolucionIntervencionRequestDTO dto) {
		validarDatosObligatorios(dto);

		EvolucionIntervencion existente = buscarOError(id);
		existente.setCompetidor(buscarCompetidor(dto.getCompetidorId()));
		existente.setIntervencion(buscarIntervencionOpcional(dto.getIntervencionId()));
		aplicarTextosYFecha(existente, dto);

		if (dto.getEntrevistasVerificado() != null) {
			existente.setEntrevistasVerificado(dto.getEntrevistasVerificado());
		}
		if (dto.getIntervencionVerificada() != null) {
			existente.setIntervencionVerificada(dto.getIntervencionVerificada());
		}
		if (dto.getResultadoVerificado() != null) {
			existente.setResultadoVerificado(dto.getResultadoVerificado());
		}

		return new EvolucionIntervencionResponseDTO(evolucionRepository.save(existente), true);
	}

	@Transactional
	public EvolucionIntervencionResponseDTO actualizarVerificacion(Integer id, EvolucionVerificacionDTO dto) {
		EvolucionIntervencion existente = buscarOError(id);

		if (dto.getEntrevistasVerificado() != null) {
			existente.setEntrevistasVerificado(dto.getEntrevistasVerificado());
		}
		if (dto.getIntervencionVerificada() != null) {
			existente.setIntervencionVerificada(dto.getIntervencionVerificada());
		}
		if (dto.getResultadoVerificado() != null) {
			existente.setResultadoVerificado(dto.getResultadoVerificado());
		}

		return new EvolucionIntervencionResponseDTO(evolucionRepository.save(existente), true);
	}

	@Transactional
	public void eliminar(Integer id) {
		EvolucionIntervencion existente = buscarOError(id);
		evolucionRepository.delete(existente);
	}

	private EvolucionIntervencion buscarOError(Integer id) {
		return evolucionRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Evolución no encontrada con id: " + id));
	}

	private Competidor buscarCompetidor(Integer idCompetidor) {
		return competidorRepository.findById(idCompetidor)
				.orElseThrow(() -> new NoSuchElementException("Competidor no encontrado con id: " + idCompetidor));
	}

	private Intervencion buscarIntervencionOpcional(Integer idIntervencion) {
		if (idIntervencion == null) {
			return null;
		}
		return intervencionRepository.findById(idIntervencion)
				.orElseThrow(() -> new NoSuchElementException("Intervención no encontrada con id: " + idIntervencion));
	}

	private void validarDatosObligatorios(EvolucionIntervencionRequestDTO dto) {
		if (dto.getCompetidorId() == null) {
			throw new IllegalArgumentException("El competidor es obligatorio.");
		}
		if (dto.getFecha() == null) {
			throw new IllegalArgumentException("La fecha es obligatoria.");
		}
	}

	private void aplicarTextosYFecha(EvolucionIntervencion evo, EvolucionIntervencionRequestDTO dto) {
		evo.setFecha(dto.getFecha());
		evo.setEntrevistas(limpiarTextoOpcional(dto.getEntrevistas()));
		evo.setIntervencionRealizada(limpiarTextoOpcional(dto.getIntervencionRealizada()));
		evo.setResultado(limpiarTextoOpcional(dto.getResultado()));
		evo.setEvolucion(limpiarTextoOpcional(dto.getEvolucion()));
		evo.setDificultades(limpiarTextoOpcional(dto.getDificultades()));
	}

	private String limpiarTextoOpcional(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		return valor.trim();
	}
}