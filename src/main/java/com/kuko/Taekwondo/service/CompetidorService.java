package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.dto.CarpetaRequestDTO;
import com.kuko.Taekwondo.dto.CompetidorRequestDTO;
import com.kuko.Taekwondo.model.Carpeta;
import com.kuko.Taekwondo.model.Competidor;
import com.kuko.Taekwondo.repository.CarpetaRepository;
import com.kuko.Taekwondo.repository.CompetidorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CompetidorService {

	private final CompetidorRepository competidorRepository;
	private final CarpetaRepository carpetaRepository;
	private final CarpetaService carpetaService;

	public CompetidorService(CompetidorRepository competidorRepository, CarpetaRepository carpetaRepository,
			CarpetaService carpetaService) {
		this.competidorRepository = competidorRepository;
		this.carpetaRepository = carpetaRepository;
		this.carpetaService = carpetaService;
	}

	@Transactional(readOnly = true)
	public List<Competidor> listarTodos() {
		return competidorRepository.findAll();
	}

	@Transactional(readOnly = true)
	public Competidor obtenerPorId(Integer id) {
		return competidorRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Competidor no encontrado con id: " + id));
	}

	@Transactional
	public Competidor crear(CompetidorRequestDTO dto) {
		validarCompetidor(dto);

		Competidor competidor = new Competidor();
		aplicarDatos(competidor, dto);

		Competidor guardado = competidorRepository.save(competidor);
		crearCarpetasIniciales(guardado);

		return guardado;
	}

	@Transactional
	public Competidor actualizar(Integer id, CompetidorRequestDTO dto) {
		validarCompetidor(dto);

		Competidor existente = obtenerPorId(id);
		aplicarDatos(existente, dto);

		return competidorRepository.save(existente);
	}

	@Transactional
	public void eliminar(Integer id) {
		Competidor existente = obtenerPorId(id);
		List<String> archivosABorrar = carpetaService.obtenerArchivosDeCompetidor(id);
		competidorRepository.delete(existente);
		competidorRepository.flush();
		carpetaService.borrarArchivosEnDisco(archivosABorrar);
	}

	@Transactional(readOnly = true)
	public List<Carpeta> listarCarpetas(Integer idCompetidor, boolean esPsicologa) {
		obtenerPorId(idCompetidor);
		if (esPsicologa) {
			return carpetaRepository.findByCompetidorIdOrderByOrdenAscNombreAsc(idCompetidor);
		}
		return carpetaRepository.findByCompetidorIdAndVisibleMaestroTrueOrderByOrdenAscNombreAsc(idCompetidor);
	}

	@Transactional
	public Carpeta crearCarpetaPersonalizada(Integer idCompetidor, CarpetaRequestDTO dto) {
		if (dto.getNombre() == null || dto.getNombre().isBlank()) {
			throw new IllegalArgumentException("El nombre de la carpeta es obligatorio.");
		}

		Competidor competidor = obtenerPorId(idCompetidor);
		List<Carpeta> actuales = carpetaRepository.findByCompetidorIdOrderByOrdenAscNombreAsc(idCompetidor);

		int siguienteOrden = actuales.stream().mapToInt(c -> c.getOrden() != null ? c.getOrden() : 0).max().orElse(0)
				+ 1;

		Carpeta nueva = new Carpeta();
		nueva.setNombre(dto.getNombre().trim());
		nueva.setAmbito("COMPETIDOR");
		nueva.setTipo("LIBRE");
		nueva.setCompetidor(competidor);
		nueva.setOrden(siguienteOrden);
		nueva.setVisibleMaestro(Boolean.TRUE.equals(dto.getVisibleMaestro()));

		return carpetaRepository.save(nueva);
	}

	private void crearCarpetasIniciales(Competidor competidor) {
		List<Carpeta> iniciales = List.of(construirCarpeta(competidor, "Información familiar", "LIBRE", 1, true),
				construirCarpeta(competidor, "Información de la entrevista", "LIBRE", 2, true),
				construirCarpeta(competidor, "Anotaciones extra", "LIBRE", 3, false),
				construirCarpeta(competidor, "Intervenciones", "FIJA", 4, true),
				construirCarpeta(competidor, "Perfil deportista", "LIBRE", 5, true));
		carpetaRepository.saveAll(iniciales);
	}

	private Carpeta construirCarpeta(Competidor competidor, String nombre, String tipo, int orden,
			boolean visibleMaestro) {
		Carpeta carpeta = new Carpeta();
		carpeta.setNombre(nombre);
		carpeta.setAmbito("COMPETIDOR");
		carpeta.setTipo(tipo);
		carpeta.setCompetidor(competidor);
		carpeta.setOrden(orden);
		carpeta.setVisibleMaestro(visibleMaestro);
		return carpeta;
	}

	private void validarCompetidor(CompetidorRequestDTO dto) {
		if (dto.getNombre() == null || dto.getNombre().isBlank()) {
			throw new IllegalArgumentException("El nombre del competidor es obligatorio.");
		}
		if (dto.getFechaNacimiento() == null) {
			throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
		}
		if (dto.getFechaNacimiento().isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
		}
	}

	private void aplicarDatos(Competidor competidor, CompetidorRequestDTO dto) {
		competidor.setNombre(dto.getNombre().trim());
		competidor.setCinturon(limpiarTextoOpcional(dto.getCinturon()));
		competidor.setFechaNacimiento(dto.getFechaNacimiento());
		competidor.setCategoria(limpiarTextoOpcional(dto.getCategoria()));
	}

	private String limpiarTextoOpcional(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		return valor.trim();
	}
}