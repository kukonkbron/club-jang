package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.model.Usuario;
import com.kuko.Taekwondo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    // Inyección de dependencias: Spring nos proporciona el repositorio automáticamente
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario registrarUsuario(Usuario usuario) {
        // Usamos el Optional como "caja": comprobamos si ya hay alguien con ese DNI
        Optional<Usuario> existente = usuarioRepository.findByDni(usuario.getDni());
        
        if (existente.isPresent()) {
            throw new IllegalArgumentException("Error: Ya existe un usuario registrado con este DNI.");
        }
        
        // TODO: En el próximo paso añadiremos seguridad para encriptar la contraseña aquí
        
        return usuarioRepository.save(usuario); // Guarda el usuario en la base de datos
    }

    public Usuario obtenerPorDni(String dni) {
        // Intentamos sacar al usuario de la caja. Si está vacía, lanzamos un error.
        return usuarioRepository.findByDni(dni)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con DNI: " + dni));
    }
}