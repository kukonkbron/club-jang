package com.kuko.Taekwondo.dto;

public class EvolucionVerificacionDTO {

	private Boolean entrevistasVerificado;
	private Boolean intervencionVerificada;
	private Boolean resultadoVerificado;

	public EvolucionVerificacionDTO() {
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