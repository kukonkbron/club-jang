package com.kuko.Taekwondo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documentos")
public class Documento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_contenido", nullable = false)
	private ContenidoCarpeta contenidoCarpeta;

	@Column(name = "nombre_original", nullable = false, length = 255)
	private String nombreOriginal;

	@Column(name = "nombre_almacenado", nullable = false, unique = true, length = 255)
	private String nombreAlmacenado;

	@Column(name = "tipo_mime", length = 100)
	private String tipoMime;

	@Column(name = "tamano_bytes")
	private Long tamanoBytes;

	@Column(name = "fecha_subida", nullable = false, updatable = false)
	private LocalDateTime fechaSubida;

	public Documento() {
	}

	@PrePersist
	protected void onCreate() {
		if (this.fechaSubida == null) {
			this.fechaSubida = LocalDateTime.now();
		}
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public ContenidoCarpeta getContenidoCarpeta() {
		return contenidoCarpeta;
	}

	public void setContenidoCarpeta(ContenidoCarpeta contenidoCarpeta) {
		this.contenidoCarpeta = contenidoCarpeta;
	}

	public String getNombreOriginal() {
		return nombreOriginal;
	}

	public void setNombreOriginal(String nombreOriginal) {
		this.nombreOriginal = nombreOriginal;
	}

	public String getNombreAlmacenado() {
		return nombreAlmacenado;
	}

	public void setNombreAlmacenado(String nombreAlmacenado) {
		this.nombreAlmacenado = nombreAlmacenado;
	}

	public String getTipoMime() {
		return tipoMime;
	}

	public void setTipoMime(String tipoMime) {
		this.tipoMime = tipoMime;
	}

	public Long getTamanoBytes() {
		return tamanoBytes;
	}

	public void setTamanoBytes(Long tamanoBytes) {
		this.tamanoBytes = tamanoBytes;
	}

	public LocalDateTime getFechaSubida() {
		return fechaSubida;
	}

	public void setFechaSubida(LocalDateTime fechaSubida) {
		this.fechaSubida = fechaSubida;
	}
}