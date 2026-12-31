package com.kuko.Taekwondo.dto;

import java.time.LocalDate;

public class EvolucionIntervencionRequestDTO {

	private Integer competidorId;
	private Integer intervencionId;
	private LocalDate fecha;
	private String entrevistas;
	private String intervencionRealizada;
	private String resultado;
	private String evolucion;
	private String dificultades;
	private Boolean entrevistasVerificado;
	private Boolean intervencionVerificada;
	private Boolean resultadoVerificado;

	public EvolucionIntervencionRequestDTO() {
	}

	public Integer getCompetidorId() {
		return competidorId;
	}

	public void setCompetidorId(Integer competidorId) {
		this.competidorId = competidorId;
	}

	public Integer getIntervencionId() {
		return intervencionId;
	}

	public void setIntervencionId(Integer intervencionId) {
		this.intervencionId = intervencionId;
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

	public Boolean getEntrevistasVerificado() {
		return entrevistasVerificado;
	}

	public void setEntrevistasVerificado(Boolean entrevistasVerificado) {
		this.entrevistasVerificado = entrevistasVerificado;
	}

	public Boolean getIntervencionVerificada() {
		return intervencionVerificada;
	}

	public void setIntervencionVerificada(Boolean intervencionVerificada) {
		this.intervencionVerificada = intervencionVerificada;
	}

	public Boolean getResultadoVerificado() {
		return resultadoVerificado;
	}

	public void setResultadoVerificado(Boolean resultadoVerificado) {
		this.resultadoVerificado = resultadoVerificado;
	}
}