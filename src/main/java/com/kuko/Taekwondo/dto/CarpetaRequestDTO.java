package com.kuko.Taekwondo.dto;

public class CarpetaRequestDTO {

	private String nombre;
	private Boolean visibleMaestro;

	public CarpetaRequestDTO() {
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public Boolean getVisibleMaestro() {
		return visibleMaestro;
	}

	public void setVisibleMaestro(Boolean visibleMaestro) {
		this.visibleMaestro = visibleMaestro;
	}
}