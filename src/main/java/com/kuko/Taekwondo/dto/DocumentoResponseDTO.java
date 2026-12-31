package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Documento;

import java.time.LocalDateTime;

public class DocumentoResponseDTO {

	private Integer id;
	private Integer contenidoId;
	private String nombreOriginal;
	private String tipoMime;
	private Long tamanoBytes;
	private LocalDateTime fechaSubida;

	public DocumentoResponseDTO(Documento documento) {
		this.id = documento.getId();
		this.contenidoId = documento.getContenidoCarpeta().getId();
		this.nombreOriginal = documento.getNombreOriginal();
		this.tipoMime = documento.getTipoMime();
		this.tamanoBytes = documento.getTamanoBytes();
		this.fechaSubida = documento.getFechaSubida();
	}

	public Integer getId() {
		return id;
	}

	public Integer getContenidoId() {
		return contenidoId;
	}

	public String getNombreOriginal() {
		return nombreOriginal;
	}

	public String getTipoMime() {
		return tipoMime;
	}

	public Long getTamanoBytes() {
		return tamanoBytes;
	}

	public LocalDateTime getFechaSubida() {
		return fechaSubida;
	}
}