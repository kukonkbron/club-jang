package com.kuko.Taekwondo.dto;

import com.kuko.Taekwondo.model.Usuario;

public class UsuarioResponseDTO {

	private Integer id;
	private String dni;
	private String nombre;
	private String apellidos;
	private String rol;
	private boolean debeCambiarPassword;

	public UsuarioResponseDTO(Usuario usuario) {
		this.id = usuario.getId();
		this.dni = usuario.getDni();
		this.nombre = usuario.getNombre();
		this.apellidos = usuario.getApellidos();
		this.rol = usuario.getRol();
		this.debeCambiarPassword = usuario.isDebeCambiarPassword();
	}

	public Integer getId() {
		return id;
	}

	public String getDni() {
		return dni;
	}

	public String getNombre() {
		return nombre;
	}

	public String getApellidos() {
		return apellidos;
	}

	public String getRol() {
		return rol;
	}

	public boolean isDebeCambiarPassword() {
		return debeCambiarPassword;
	}
}