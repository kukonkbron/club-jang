package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.EvolucionIntervencion;

import java.time.LocalDate;

public class EvolucionIntervencionResponseDTO {

	private Integer id;
	private Integer competidorId;
	private String competidorNombre;
	private Integer intervencionId;
	private String intervencionNombre;
	private String autorNombre;
	private LocalDate fecha;
	private String entrevistas;
	private String intervencionRealizada;
	private String resultado;
	private String evolucion;
	private String dificultades;
	private boolean entrevistasVerificado;
	private boolean intervencionVerificada;
	private boolean resultadoVerificado;

	public EvolucionIntervencionResponseDTO(EvolucionIntervencion evolucion, boolean esPsicologa) {
		this.id = evolucion.getId();
		this.competidorId = evolucion.getCompetidor().getId();
		this.competidorNombre = evolucion.getCompetidor().getNombre();

		if (evolucion.getIntervencion() != null && (esPsicologa || evolucion.getIntervencion().isVisibleMaestro())) {
			this.intervencionId = evolucion.getIntervencion().getId();
			this.intervencionNombre = evolucion.getIntervencion().getNombre();
		}

		this.autorNombre = (evolucion.getUsuario() != null)
				? (evolucion.getUsuario().getNombre() + " " + evolucion.getUsuario().getApellidos()).trim()
				: null;
		this.fecha = evolucion.getFecha();
		this.entrevistas = evolucion.getEntrevistas();
		this.intervencionRealizada = evolucion.getIntervencionRealizada();
		this.resultado = evolucion.getResultado();
		this.evolucion = evolucion.getEvolucion();
		this.dificultades = evolucion.getDificultades();
		this.entrevistasVerificado = evolucion.isEntrevistasVerificado();
		this.intervencionVerificada = evolucion.isIntervencionVerificada();
		this.resultadoVerificado = evolucion.isResultadoVerificado();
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

	public Integer getIntervencionId() {
		return intervencionId;
	}

	public String getIntervencionNombre() {
		return intervencionNombre;
	}

	public String getAutorNombre() {
		return autorNombre;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public String getEntrevistas() {
		return entrevistas;
	}

	public String getIntervencionRealizada() {
		return intervencionRealizada;
	}

	public String getResultado() {
		return resultado;
	}

	public String getEvolucion() {
		return evolucion;
	}

	public String getDificultades() {
		return dificultades;
	}

	public boolean isEntrevistasVerificado() {
		return entrevistasVerificado;
	}

	public boolean isIntervencionVerificada() {
		return intervencionVerificada;
	}

	public boolean isResultadoVerificado() {
		return resultadoVerificado;
	}
}