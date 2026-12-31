package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Intervencion;

public class IntervencionResumenDTO {

	private Integer id;
	private String nombre;
	private boolean visibleMaestro;

	public IntervencionResumenDTO(Intervencion intervencion) {
		this.id = intervencion.getId();
		this.nombre = intervencion.getNombre();
		this.visibleMaestro = intervencion.isVisibleMaestro();
	}

	public Integer getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public boolean isVisibleMaestro() {
		return visibleMaestro;
	}
}