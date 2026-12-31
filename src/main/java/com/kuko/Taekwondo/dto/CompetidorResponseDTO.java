package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Competidor;

import java.time.LocalDate;
import java.time.Period;

public class CompetidorResponseDTO {

	private Integer id;
	private String nombre;
	private String cinturon;
	private LocalDate fechaNacimiento;
	private Integer edad;
	private String categoria;

	public CompetidorResponseDTO(Competidor competidor) {
		this.id = competidor.getId();
		this.nombre = competidor.getNombre();
		this.cinturon = competidor.getCinturon();
		this.fechaNacimiento = competidor.getFechaNacimiento();
		this.edad = (competidor.getFechaNacimiento() != null)
				? Period.between(competidor.getFechaNacimiento(), LocalDate.now()).getYears()
				: null;
		this.categoria = competidor.getCategoria();
	}

	public Integer getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getCinturon() {
		return cinturon;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public Integer getEdad() {
		return edad;
	}

	public String getCategoria() {
		return categoria;
	}
}