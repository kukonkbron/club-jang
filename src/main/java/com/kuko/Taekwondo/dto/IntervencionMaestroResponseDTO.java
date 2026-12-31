package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Intervencion;

public class IntervencionMaestroResponseDTO {

	private Integer id;
	private String nombre;
	private String baseCientifica;
	private String dirigidoA;
	private String comoRealizar;

	public IntervencionMaestroResponseDTO(Intervencion intervencion) {
		this.id = intervencion.getId();
		this.nombre = intervencion.getNombre();
		this.baseCientifica = intervencion.getBaseCientifica();
		this.dirigidoA = intervencion.getDirigidoA();
		this.comoRealizar = intervencion.getComoRealizar();
	}

	public Integer getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getBaseCientifica() {
		return baseCientifica;
	}

	public String getDirigidoA() {
		return dirigidoA;
	}

	public String getComoRealizar() {
		return comoRealizar;
	}
}