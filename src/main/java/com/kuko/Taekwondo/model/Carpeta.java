package com.kuko.Taekwondo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "carpetas")
public class Carpeta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 100)
	private String nombre;

	// 'PRINCIPAL' o 'COMPETIDOR'
	@Column(nullable = false, length = 20)
	private String ambito;

	// 'FIJA' (pantalla propia) o 'LIBRE' (notas y documentos)
	@Column(nullable = false, length = 20)
	private String tipo;

	// null en las carpetas de PRINCIPAL; asociado al alumno en COMPETIDOR
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_competidor")
	private Competidor competidor;

	@Column(nullable = false)
	private Integer orden = 0;

	@Column(name = "fecha_creacion", nullable = false, updatable = false)
	private LocalDateTime fechaCreacion;

	@Column(name = "visible_maestro", nullable = false)
	private boolean visibleMaestro = false;

	public Carpeta() {
	}

	@PrePersist
	protected void onCreate() {
		if (this.fechaCreacion == null) {
			this.fechaCreacion = LocalDateTime.now();
		}
		if (this.orden == null) {
			this.orden = 0;
		}
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public boolean isVisibleMaestro() {
		return visibleMaestro;
	}

	public void setVisibleMaestro(boolean visibleMaestro) {
		this.visibleMaestro = visibleMaestro;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getAmbito() {
		return ambito;
	}

	public void setAmbito(String ambito) {
		this.ambito = ambito;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public Competidor getCompetidor() {
		return competidor;
	}

	public void setCompetidor(Competidor competidor) {
		this.competidor = competidor;
	}

	public Integer getOrden() {
		return orden;
	}

	public void setOrden(Integer orden) {
		this.orden = orden;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(LocalDateTime fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}
}