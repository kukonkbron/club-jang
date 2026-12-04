package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    
    // Spring Boot escribirá el SQL por nosotros solo con leer el nombre de este método
    Optional<Usuario> findByDni(String dni);
}