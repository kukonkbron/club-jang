package com.kuko.Taekwondo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "intervenciones")
public class Intervencion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "visible_maestro", nullable = false)
	private boolean visibleMaestro = true;

	@Column(nullable = false, length = 150)
	private String nombre;

	@Column(name = "base_cientifica", columnDefinition = "TEXT")
	private String baseCientifica;

	@Column(name = "dirigido_a", columnDefinition = "TEXT")
	private String dirigidoA;

	@Column(name = "como_realizar", columnDefinition = "TEXT")
	private String comoRealizar;

	@Column(columnDefinition = "TEXT")
	private String materiales;

	@Column(columnDefinition = "TEXT")
	private String modificaciones;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario")
	private Usuario usuario;

	public Intervencion() {
	}

	public boolean isVisibleMaestro() {
		return visibleMaestro;
	}

	public void setVisibleMaestro(boolean visibleMaestro) {
		this.visibleMaestro = visibleMaestro;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}
}