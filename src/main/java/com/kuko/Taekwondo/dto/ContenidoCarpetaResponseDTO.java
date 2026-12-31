package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.ContenidoCarpeta;

import java.time.LocalDateTime;
import java.util.List;

public class ContenidoCarpetaResponseDTO {

	private Integer id;
	private Integer carpetaId;
	private String titulo;
	private String contenido;
	private String autorNombre;
	private LocalDateTime fechaCreacion;
	private LocalDateTime fechaActualizacion;
	private List<DocumentoResponseDTO> documentos;

	public ContenidoCarpetaResponseDTO(ContenidoCarpeta entrada, List<DocumentoResponseDTO> documentos) {
		this.id = entrada.getId();
		this.carpetaId = entrada.getCarpeta().getId();
		this.titulo = entrada.getTitulo();
		this.contenido = entrada.getContenido();
		this.autorNombre = (entrada.getUsuario() != null)
				? (entrada.getUsuario().getNombre() + " " + entrada.getUsuario().getApellidos()).trim()
				: null;
		this.fechaCreacion = entrada.getFechaCreacion();
		this.fechaActualizacion = entrada.getFechaActualizacion();
		this.documentos = documentos;
	}

	public Integer getId() {
		return id;
	}

	public Integer getCarpetaId() {
		return carpetaId;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getContenido() {
		return contenido;
	}

	public String getAutorNombre() {
		return autorNombre;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}

	public LocalDateTime getFechaActualizacion() {
		return fechaActualizacion;
	}

	public List<DocumentoResponseDTO> getDocumentos() {
		return documentos;
	}
}