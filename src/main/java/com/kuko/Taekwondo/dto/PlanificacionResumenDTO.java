package com.kuko.Taekwondo.dto;

import java.util.List;

public class PlanificacionResumenDTO {

	private int totalRegistros;
	private boolean todasEntrevistasVerificadas;
	private boolean todasIntervencionesVerificadas;
	private boolean todosResultadosVerificados;
	private List<EvolucionIntervencionResponseDTO> evoluciones;

	public PlanificacionResumenDTO(List<EvolucionIntervencionResponseDTO> evoluciones) {
		this.evoluciones = evoluciones;
		this.totalRegistros = evoluciones.size();
		boolean hayRegistros = !evoluciones.isEmpty();
		this.todasEntrevistasVerificadas = hayRegistros
				&& evoluciones.stream().allMatch(EvolucionIntervencionResponseDTO::isEntrevistasVerificado);
		this.todasIntervencionesVerificadas = hayRegistros
				&& evoluciones.stream().allMatch(EvolucionIntervencionResponseDTO::isIntervencionVerificada);
		this.todosResultadosVerificados = hayRegistros
				&& evoluciones.stream().allMatch(EvolucionIntervencionResponseDTO::isResultadoVerificado);
	}

	public int getTotalRegistros() {
		return totalRegistros;
	}

	public boolean isTodasEntrevistasVerificadas() {
		return todasEntrevistasVerificadas;
	}

	public boolean isTodasIntervencionesVerificadas() {
		return todasIntervencionesVerificadas;
	}

	public boolean isTodosResultadosVerificados() {
		return todosResultadosVerificados;
	}

	public List<EvolucionIntervencionResponseDTO> getEvoluciones() {
		return evoluciones;
	}
}