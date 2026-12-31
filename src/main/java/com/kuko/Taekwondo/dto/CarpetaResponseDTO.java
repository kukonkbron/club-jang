package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Carpeta;

import java.time.LocalDateTime;

public class CarpetaResponseDTO {

	private Integer id;
	private String nombre;
	private String ambito;
	private String tipo;
	private Integer competidorId;
	private Integer orden;
	private boolean visibleMaestro;
	private LocalDateTime fechaCreacion;

	public CarpetaResponseDTO(Carpeta carpeta) {
		this.id = carpeta.getId();
		this.nombre = carpeta.getNombre();
		this.ambito = carpeta.getAmbito();
		this.tipo = carpeta.getTipo();
		this.competidorId = (carpeta.getCompetidor() != null) ? carpeta.getCompetidor().getId() : null;
		this.orden = carpeta.getOrden();
		this.visibleMaestro = carpeta.isVisibleMaestro();
		this.fechaCreacion = carpeta.getFechaCreacion();
	}

	public Integer getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getAmbito() {
		return ambito;
	}

	public String getTipo() {
		return tipo;
	}

	public Integer getCompetidorId() {
		return competidorId;
	}

	public Integer getOrden() {
		return orden;
	}

	public boolean isVisibleMaestro() {
		return visibleMaestro;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}
}