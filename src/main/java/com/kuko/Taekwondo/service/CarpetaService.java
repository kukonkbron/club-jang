package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.dto.CarpetaRequestDTO;
import com.kuko.Taekwondo.dto.ContenidoCarpetaRequestDTO;
import com.kuko.Taekwondo.dto.ContenidoCarpetaResponseDTO;
import com.kuko.Taekwondo.dto.DocumentoResponseDTO;
import com.kuko.Taekwondo.model.Carpeta;
import com.kuko.Taekwondo.model.ContenidoCarpeta;
import com.kuko.Taekwondo.model.Documento;
import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.CarpetaRepository;
import com.kuko.Taekwondo.repository.ContenidoCarpetaRepository;
import com.kuko.Taekwondo.repository.DocumentoRepository;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

@Service
public class CarpetaService {

	private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(".pdf", ".doc", ".docx", ".odt", ".txt", ".png",
			".jpg", ".jpeg", ".webp", ".xls", ".xlsx");

	public record DocumentoDescarga(Documento documento, Resource recurso) {
	}

	private final CarpetaRepository carpetaRepository;
	private final ContenidoCarpetaRepository contenidoRepository;
	private final DocumentoRepository documentoRepository;
	private final UsuarioRepository usuarioRepository;
	private final Path storageDir;

	public CarpetaService(CarpetaRepository carpetaRepository, ContenidoCarpetaRepository contenidoRepository,
			DocumentoRepository documentoRepository, UsuarioRepository usuarioRepository,
			@Value("${app.storage.dir:./uploads}") String storageDirPath) {
		this.carpetaRepository = carpetaRepository;
		this.contenidoRepository = contenidoRepository;
		this.documentoRepository = documentoRepository;
		this.usuarioRepository = usuarioRepository;
		this.storageDir = Paths.get(storageDirPath).toAbsolutePath().normalize();
	}

	@Transactional(readOnly = true)
	public List<Carpeta> listarCarpetasPrincipales(boolean esPsicologa) {
		if (esPsicologa) {
			return carpetaRepository.findByAmbitoAndCompetidorIsNullOrderByOrdenAscNombreAsc("PRINCIPAL");
		}
		return carpetaRepository
				.findByAmbitoAndCompetidorIsNullAndVisibleMaestroTrueOrderByOrdenAscNombreAsc("PRINCIPAL");
	}

	@Transactional
	public Carpeta crearCarpetaPrincipal(CarpetaRequestDTO dto) {
		if (dto.getNombre() == null || dto.getNombre().isBlank()) {
			throw new IllegalArgumentException("El nombre de la carpeta es obligatorio.");
		}

		List<Carpeta> actuales = listarCarpetasPrincipales(true);
		int siguienteOrden = actuales.stream().mapToInt(c -> c.getOrden() != null ? c.getOrden() : 0).max().orElse(0)
				+ 1;

		Carpeta nueva = new Carpeta();
		nueva.setNombre(dto.getNombre().trim());
		nueva.setAmbito("PRINCIPAL");
		nueva.setTipo("LIBRE");
		nueva.setCompetidor(null);
		nueva.setOrden(siguienteOrden);
		nueva.setVisibleMaestro(Boolean.TRUE.equals(dto.getVisibleMaestro()));

		return carpetaRepository.save(nueva);
	}

	@Transactional
	public Carpeta actualizarCarpeta(Integer idCarpeta, CarpetaRequestDTO dto) {
		if (dto.getNombre() == null || dto.getNombre().isBlank()) {
			throw new IllegalArgumentException("El nombre de la carpeta es obligatorio.");
		}

		Carpeta carpeta = obtenerCarpeta(idCarpeta);
		validarEsLibre(carpeta, "No se puede modificar una carpeta fija.");

		carpeta.setNombre(dto.getNombre().trim());
		if (dto.getVisibleMaestro() != null) {
			carpeta.setVisibleMaestro(dto.getVisibleMaestro());
		}
		return carpetaRepository.save(carpeta);
	}

	@Transactional
	public void eliminarCarpeta(Integer idCarpeta) {
		Carpeta carpeta = obtenerCarpeta(idCarpeta);
		validarEsLibre(carpeta, "No se puede eliminar una carpeta fija.");

		List<String> archivosABorrar = new ArrayList<>();
		List<ContenidoCarpeta> entradas = contenidoRepository.findByCarpetaIdOrderByFechaActualizacionDesc(idCarpeta);
		for (ContenidoCarpeta entrada : entradas) {
			documentoRepository.findByContenidoCarpetaIdOrderByFechaSubidaDesc(entrada.getId())
					.forEach(doc -> archivosABorrar.add(doc.getNombreAlmacenado()));
		}

		carpetaRepository.delete(carpeta);
		carpetaRepository.flush();
		archivosABorrar.forEach(this::borrarArchivoEnDisco);
	}

	@Transactional(readOnly = true)
	public List<ContenidoCarpetaResponseDTO> listarContenidos(Integer idCarpeta, boolean esPsicologa) {
		Carpeta carpeta = obtenerCarpeta(idCarpeta);
		validarAccesoLectura(carpeta, esPsicologa);
		validarEsLibre(carpeta, "Esta carpeta es fija y no contiene notas libres.");

		return contenidoRepository.findByCarpetaIdOrderByFechaActualizacionDesc(idCarpeta).stream()
				.map(this::mapearContenido).toList();
	}

	@Transactional
	public ContenidoCarpetaResponseDTO crearContenido(Integer idCarpeta, ContenidoCarpetaRequestDTO dto,
			String dniUsuario) {
		Carpeta carpeta = obtenerCarpeta(idCarpeta);
		validarEsLibre(carpeta, "No se pueden añadir notas a una carpeta fija.");
		validarContenido(dto);

		Usuario autor = usuarioRepository.findByDni(dniUsuario).orElse(null);

		ContenidoCarpeta entrada = new ContenidoCarpeta();
		entrada.setCarpeta(carpeta);
		entrada.setUsuario(autor);
		entrada.setTitulo(dto.getTitulo().trim());
		entrada.setContenido(dto.getContenido());

		ContenidoCarpeta guardada = contenidoRepository.save(entrada);
		return new ContenidoCarpetaResponseDTO(guardada, List.of());
	}

	@Transactional
	public ContenidoCarpetaResponseDTO actualizarContenido(Integer idContenido, ContenidoCarpetaRequestDTO dto) {
		validarContenido(dto);

		ContenidoCarpeta entrada = obtenerContenido(idContenido);
		entrada.setTitulo(dto.getTitulo().trim());
		entrada.setContenido(dto.getContenido());

		ContenidoCarpeta guardada = contenidoRepository.save(entrada);
		return mapearContenido(guardada);
	}

	@Transactional
	public void eliminarContenido(Integer idContenido) {
		ContenidoCarpeta entrada = obtenerContenido(idContenido);
		List<String> archivosABorrar = documentoRepository.findByContenidoCarpetaIdOrderByFechaSubidaDesc(idContenido)
				.stream().map(Documento::getNombreAlmacenado).toList();

		contenidoRepository.delete(entrada);
		contenidoRepository.flush();
		archivosABorrar.forEach(this::borrarArchivoEnDisco);
	}

	@Transactional
	public DocumentoResponseDTO subirDocumento(Integer idContenido, MultipartFile archivo) {
		if (archivo == null || archivo.isEmpty()) {
			throw new IllegalArgumentException("Debes seleccionar un archivo no vacío.");
		}

		ContenidoCarpeta entrada = obtenerContenido(idContenido);
		String rawNombre = archivo.getOriginalFilename();
		if (rawNombre == null || rawNombre.isBlank()) {
			throw new IllegalArgumentException("El archivo no tiene un nombre válido.");
		}

		String nombreOriginal = Paths.get(rawNombre).getFileName().toString();
		String extension = extraerExtension(nombreOriginal);
		if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
			throw new IllegalArgumentException("Tipo de archivo no permitido: " + extension);
		}

		String nombreAlmacenado = UUID.randomUUID() + extension;
		Path destino = resolverRutaSegura(nombreAlmacenado);

		try {
			Files.createDirectories(storageDir);
			Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new RuntimeException("No se pudo guardar el archivo en el servidor.", e);
		}

		try {
			Documento documento = new Documento();
			documento.setContenidoCarpeta(entrada);
			documento.setNombreOriginal(nombreOriginal);
			documento.setNombreAlmacenado(nombreAlmacenado);
			String mime = archivo.getContentType();
			documento.setTipoMime((mime != null && !mime.isBlank()) ? mime : "application/octet-stream");
			documento.setTamanoBytes(archivo.getSize());

			Documento guardado = documentoRepository.save(documento);
			return new DocumentoResponseDTO(guardado);
		} catch (RuntimeException e) {
			borrarArchivoEnDisco(nombreAlmacenado);
			throw e;
		}
	}

	@Transactional(readOnly = true)
	public DocumentoDescarga cargarDocumento(Integer idDocumento, boolean esPsicologa) {
		Documento documento = documentoRepository.findById(idDocumento)
				.orElseThrow(() -> new NoSuchElementException("Documento no encontrado con id: " + idDocumento));

		validarAccesoLectura(documento.getContenidoCarpeta().getCarpeta(), esPsicologa);

		Path ruta = resolverRutaSegura(documento.getNombreAlmacenado());
		try {
			Resource recurso = new UrlResource(ruta.toUri());
			if (!recurso.exists() || !recurso.isReadable()) {
				throw new NoSuchElementException("El archivo físico no existe en el servidor.");
			}
			return new DocumentoDescarga(documento, recurso);
		} catch (MalformedURLException e) {
			throw new RuntimeException("Error al localizar el archivo.", e);
		}
	}

	@Transactional
	public void eliminarDocumento(Integer idDocumento) {
		Documento documento = documentoRepository.findById(idDocumento)
				.orElseThrow(() -> new NoSuchElementException("Documento no encontrado con id: " + idDocumento));

		String nombreAlmacenado = documento.getNombreAlmacenado();
		documentoRepository.delete(documento);
		documentoRepository.flush();
		borrarArchivoEnDisco(nombreAlmacenado);
	}

	private Carpeta obtenerCarpeta(Integer idCarpeta) {
		return carpetaRepository.findById(idCarpeta)
				.orElseThrow(() -> new NoSuchElementException("Carpeta no encontrada con id: " + idCarpeta));
	}

	private ContenidoCarpeta obtenerContenido(Integer idContenido) {
		return contenidoRepository.findById(idContenido)
				.orElseThrow(() -> new NoSuchElementException("Entrada no encontrada con id: " + idContenido));
	}

	private void validarAccesoLectura(Carpeta carpeta, boolean esPsicologa) {
		if (!esPsicologa && !carpeta.isVisibleMaestro()) {
			throw new AccessDeniedException("No tienes permiso para acceder a esta carpeta.");
		}
	}

	private void validarEsLibre(Carpeta carpeta, String mensaje) {
		if (!"LIBRE".equalsIgnoreCase(carpeta.getTipo())) {
			throw new IllegalStateException(mensaje);
		}
	}

	private void validarContenido(ContenidoCarpetaRequestDTO dto) {
		if (dto.getTitulo() == null || dto.getTitulo().isBlank()) {
			throw new IllegalArgumentException("El título de la entrada es obligatorio.");
		}
	}

	private ContenidoCarpetaResponseDTO mapearContenido(ContenidoCarpeta entrada) {
		List<DocumentoResponseDTO> docs = documentoRepository
				.findByContenidoCarpetaIdOrderByFechaSubidaDesc(entrada.getId()).stream().map(DocumentoResponseDTO::new)
				.toList();
		return new ContenidoCarpetaResponseDTO(entrada, docs);
	}

	private String extraerExtension(String nombreOriginal) {
		int ultimoPunto = nombreOriginal.lastIndexOf('.');
		if (ultimoPunto <= 0 || ultimoPunto == nombreOriginal.length() - 1) {
			return "";
		}
		return nombreOriginal.substring(ultimoPunto).toLowerCase();
	}

	private Path resolverRutaSegura(String nombreAlmacenado) {
		Path ruta = storageDir.resolve(nombreAlmacenado).normalize();
		if (!ruta.startsWith(storageDir)) {
			throw new IllegalArgumentException("Ruta de archivo no válida.");
		}
		return ruta;
	}

	private void borrarArchivoEnDisco(String nombreAlmacenado) {
		try {
			Files.deleteIfExists(resolverRutaSegura(nombreAlmacenado));
		} catch (IOException ignored) {
		}
	}

	@Transactional(readOnly = true)
	public List<String> obtenerArchivosDeCompetidor(Integer idCompetidor) {
		List<String> archivos = new ArrayList<>();
		List<Carpeta> carpetas = carpetaRepository.findByCompetidorIdOrderByOrdenAscNombreAsc(idCompetidor);
		for (Carpeta carpeta : carpetas) {
			List<ContenidoCarpeta> entradas = contenidoRepository
					.findByCarpetaIdOrderByFechaActualizacionDesc(carpeta.getId());
			for (ContenidoCarpeta entrada : entradas) {
				documentoRepository.findByContenidoCarpetaIdOrderByFechaSubidaDesc(entrada.getId())
						.forEach(doc -> archivos.add(doc.getNombreAlmacenado()));
			}
		}
		return archivos;
	}

	public void borrarArchivosEnDisco(List<String> nombresAlmacenados) {
		nombresAlmacenados.forEach(this::borrarArchivoEnDisco);
	}
}