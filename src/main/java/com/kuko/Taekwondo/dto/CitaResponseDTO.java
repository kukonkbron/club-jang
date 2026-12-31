package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Cita;

import java.time.LocalDateTime;

public class CitaResponseDTO {

	private Integer id;
	private Integer competidorId;
	private String competidorNombre;
	private String autorNombre;
	private LocalDateTime fechaInicio;
	private LocalDateTime fechaFin;
	private String tipoCita;
	private String googleEventId;

	public CitaResponseDTO(Cita cita) {
		this.id = cita.getId();
		if (cita.getCompetidor() != null) {
			this.competidorId = cita.getCompetidor().getId();
			this.competidorNombre = cita.getCompetidor().getNombre();
		}
		this.autorNombre = (cita.getUsuario() != null)
				? (cita.getUsuario().getNombre() + " " + cita.getUsuario().getApellidos()).trim()
				: null;
		this.fechaInicio = cita.getFechaInicio();
		this.fechaFin = cita.getFechaFin();
		this.tipoCita = cita.getTipoCita();
		this.googleEventId = cita.getGoogleEventId();
	}

	public Integer getId() {
		return id;
	}

	public Integer getCompetidorId() {
		return competidorId;
	}

	public String getCompetidorNombre() {
		return competidorNombre;
	}

	public String getAutorNombre() {
		return autorNombre;
	}

	public LocalDateTime getFechaInicio() {
		return fechaInicio;
	}

	public LocalDateTime getFechaFin() {
		return fechaFin;
	}

	public String getTipoCita() {
		return tipoCita;
	}

	public String getGoogleEventId() {
		return googleEventId;
	}
}