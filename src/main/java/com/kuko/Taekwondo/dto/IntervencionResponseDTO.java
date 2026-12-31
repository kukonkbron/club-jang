package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Intervencion;

public class IntervencionResponseDTO {

	private Integer id;
	private String nombre;
	private String baseCientifica;
	private String dirigidoA;
	private String comoRealizar;
	private String materiales;
	private String modificaciones;
	private boolean visibleMaestro;
	private String autorNombre;

	public IntervencionResponseDTO(Intervencion intervencion) {
		this.id = intervencion.getId();
		this.nombre = intervencion.getNombre();
		this.baseCientifica = intervencion.getBaseCientifica();
		this.dirigidoA = intervencion.getDirigidoA();
		this.comoRealizar = intervencion.getComoRealizar();
		this.materiales = intervencion.getMateriales();
		this.modificaciones = intervencion.getModificaciones();
		this.visibleMaestro = intervencion.isVisibleMaestro();
		this.autorNombre = (intervencion.getUsuario() != null)
				? (intervencion.getUsuario().getNombre() + " " + intervencion.getUsuario().getApellidos()).trim()
				: null;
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

	public String getMateriales() {
		return materiales;
	}

	public String getModificaciones() {
		return modificaciones;
	}

	public boolean isVisibleMaestro() {
		return visibleMaestro;
	}

	public String getAutorNombre() {
		return autorNombre;
	}
}