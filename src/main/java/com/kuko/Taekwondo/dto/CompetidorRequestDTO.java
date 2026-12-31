package com.kuko.Taekwondo.dto;

import java.time.LocalDate;

public class CompetidorRequestDTO {

	private String nombre;
	private String cinturon;
	private LocalDate fechaNacimiento;
	private String categoria;

	public CompetidorRequestDTO() {
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCinturon() {
		return cinturon;
	}

	public void setCinturon(String cinturon) {
		this.cinturon = cinturon;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}
}