package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.dto.IntervencionMaestroResponseDTO;
import com.kuko.Taekwondo.dto.IntervencionRequestDTO;
import com.kuko.Taekwondo.dto.IntervencionResponseDTO;
import com.kuko.Taekwondo.dto.IntervencionResumenDTO;
import com.kuko.Taekwondo.model.Intervencion;
import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.IntervencionRepository;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class IntervencionService {

	private final IntervencionRepository intervencionRepository;
	private final UsuarioRepository usuarioRepository;

	public IntervencionService(IntervencionRepository intervencionRepository, UsuarioRepository usuarioRepository) {
		this.intervencionRepository = intervencionRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Transactional(readOnly = true)
	public List<IntervencionResumenDTO> listar(boolean esPsicologa) {
		List<Intervencion> lista = esPsicologa ? intervencionRepository.findAllByOrderByNombreAsc()
				: intervencionRepository.findByVisibleMaestroTrueOrderByNombreAsc();

		return lista.stream().map(IntervencionResumenDTO::new).toList();
	}

	@Transactional(readOnly = true)
	public Object obtenerPorId(Integer id, boolean esPsicologa) {
		Intervencion intervencion = buscarOError(id);

		if (esPsicologa) {
			return new IntervencionResponseDTO(intervencion);
		}

		if (!intervencion.isVisibleMaestro()) {
			throw new AccessDeniedException("No tienes permiso para ver esta intervención.");
		}

		return new IntervencionMaestroResponseDTO(intervencion);
	}

	@Transactional
	public IntervencionResponseDTO crear(IntervencionRequestDTO dto, String dniUsuario) {
		validarNombre(dto);

		Usuario autor = usuarioRepository.findByDni(dniUsuario).orElse(null);

		Intervencion intervencion = new Intervencion();
		aplicarDatos(intervencion, dto);
		intervencion.setVisibleMaestro(dto.getVisibleMaestro() == null || dto.getVisibleMaestro());
		intervencion.setUsuario(autor);

		return new IntervencionResponseDTO(intervencionRepository.save(intervencion));
	}

	@Transactional
	public IntervencionResponseDTO actualizar(Integer id, IntervencionRequestDTO dto) {
		validarNombre(dto);

		Intervencion existente = buscarOError(id);
		aplicarDatos(existente, dto);
		if (dto.getVisibleMaestro() != null) {
			existente.setVisibleMaestro(dto.getVisibleMaestro());
		}

		return new IntervencionResponseDTO(intervencionRepository.save(existente));
	}

	@Transactional
	public void eliminar(Integer id) {
		Intervencion existente = buscarOError(id);
		intervencionRepository.delete(existente);
	}

	private Intervencion buscarOError(Integer id) {
		return intervencionRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Intervención no encontrada con id: " + id));
	}

	private void validarNombre(IntervencionRequestDTO dto) {
		if (dto.getNombre() == null || dto.getNombre().isBlank()) {
			throw new IllegalArgumentException("El nombre de la intervención es obligatorio.");
		}
	}

	private void aplicarDatos(Intervencion intervencion, IntervencionRequestDTO dto) {
		intervencion.setNombre(dto.getNombre().trim());
		intervencion.setBaseCientifica(limpiarTextoOpcional(dto.getBaseCientifica()));
		intervencion.setDirigidoA(limpiarTextoOpcional(dto.getDirigidoA()));
		intervencion.setComoRealizar(limpiarTextoOpcional(dto.getComoRealizar()));
		intervencion.setMateriales(limpiarTextoOpcional(dto.getMateriales()));
		intervencion.setModificaciones(limpiarTextoOpcional(dto.getModificaciones()));
	}

	private String limpiarTextoOpcional(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		return valor.trim();
	}
}