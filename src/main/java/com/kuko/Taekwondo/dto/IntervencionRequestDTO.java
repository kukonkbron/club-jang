package com.kuko.Taekwondo.dto;

public class IntervencionRequestDTO {

	private String nombre;
	private String baseCientifica;
	private String dirigidoA;
	private String comoRealizar;
	private String materiales;
	private String modificaciones;
	private Boolean visibleMaestro;

	public IntervencionRequestDTO() {
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getBaseCientifica() {
		return baseCientifica;
	}

	public void setBaseCientifica(String baseCientifica) {
		this.baseCientifica = baseCientifica;
	}

	public String getDirigidoA() {
		return dirigidoA;
	}

	public void setDirigidoA(String dirigidoA) {
		this.dirigidoA = dirigidoA;
	}

	public String getComoRealizar() {
		return comoRealizar;
	}

	public void setComoRealizar(String comoRealizar) {
		this.comoRealizar = comoRealizar;
	}

	public String getMateriales() {
		return materiales;
	}

	public void setMateriales(String materiales) {
		this.materiales = materiales;
	}

	public String getModificaciones() {
		return modificaciones;
	}

	public void setModificaciones(String modificaciones) {
		this.modificaciones = modificaciones;
	}

	public Boolean getVisibleMaestro() {
		return visibleMaestro;
	}

	public void setVisibleMaestro(Boolean visibleMaestro) {
		this.visibleMaestro = visibleMaestro;
	}
}