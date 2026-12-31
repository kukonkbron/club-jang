package com.kuko.Taekwondo.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "evoluciones_intervencion")
public class EvolucionIntervencion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_competidor", nullable = false)
	private Competidor competidor;

	@Column(name = "entrevistas_verificado", nullable = false)
	private boolean entrevistasVerificado = false;

	@Column(name = "intervencion_verificada", nullable = false)
	private boolean intervencionVerificada = false;

	@Column(name = "resultado_verificado", nullable = false)
	private boolean resultadoVerificado = false;

	// Opcional: se vincula a un taller del catálogo o queda en null
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_intervencion")
	private Intervencion intervencion;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario")
	private Usuario usuario;

	@Column(nullable = false)
	private LocalDate fecha;

	@Column(columnDefinition = "TEXT")
	private String entrevistas;

	@Column(name = "intervencion_realizada", columnDefinition = "TEXT")
	private String intervencionRealizada;

	@Column(columnDefinition = "TEXT")
	private String resultado;

	@Column(columnDefinition = "TEXT")
	private String evolucion;

	@Column(columnDefinition = "TEXT")
	private String dificultades;

	public EvolucionIntervencion() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public boolean isEntrevistasVerificado() {
		return entrevistasVerificado;
	}

	public void setEntrevistasVerificado(boolean entrevistasVerificado) {
		this.entrevistasVerificado = entrevistasVerificado;
	}

	public boolean isIntervencionVerificada() {
		return intervencionVerificada;
	}

	public void setIntervencionVerificada(boolean intervencionVerificada) {
		this.intervencionVerificada = intervencionVerificada;
	}

	public boolean isResultadoVerificado() {
		return resultadoVerificado;
	}

	public void setResultadoVerificado(boolean resultadoVerificado) {
		this.resultadoVerificado = resultadoVerificado;
	}

	public Competidor getCompetidor() {
		return competidor;
	}

	public void setCompetidor(Competidor competidor) {
		this.competidor = competidor;
	}

	public Intervencion getIntervencion() {
		return intervencion;
	}

	public void setIntervencion(Intervencion intervencion) {
		this.intervencion = intervencion;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public String getEntrevistas() {
		return entrevistas;
	}

	public void setEntrevistas(String entrevistas) {
		this.entrevistas = entrevistas;
	}

	public String getIntervencionRealizada() {
		return intervencionRealizada;
	}

	public void setIntervencionRealizada(String intervencionRealizada) {
		this.intervencionRealizada = intervencionRealizada;
	}

	public String getResultado() {
		return resultado;
	}

	public void setResultado(String resultado) {
		this.resultado = resultado;
	}

	public String getEvolucion() {
		return evolucion;
	}

	public void setEvolucion(String evolucion) {
		this.evolucion = evolucion;
	}

	public String getDificultades() {
		return dificultades;
	}

	public void setDificultades(String dificultades) {
		this.dificultades = dificultades;
	}
}