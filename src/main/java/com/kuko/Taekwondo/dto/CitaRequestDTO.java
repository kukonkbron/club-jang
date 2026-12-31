package com.kuko.Taekwondo.dto;

import java.time.LocalDateTime;

public class CitaRequestDTO {

	private Integer competidorId;
	private LocalDateTime fechaInicio;
	private LocalDateTime fechaFin;
	private String tipoCita;

	public CitaRequestDTO() {
	}

	public Integer getCompetidorId() {
		return competidorId;
	}

	public void setCompetidorId(Integer competidorId) {
		this.competidorId = competidorId;
	}

	public LocalDateTime getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(LocalDateTime fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public LocalDateTime getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(LocalDateTime fechaFin) {
		this.fechaFin = fechaFin;
	}

	public String getTipoCita() {
		return tipoCita;
	}

	public void setTipoCita(String tipoCita) {
		this.tipoCita = tipoCita;
	}
}