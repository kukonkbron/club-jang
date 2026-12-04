package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.Competidor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetidorRepository extends JpaRepository<Competidor, Integer> {
    
    // Busca todos los competidores que pertenezcan a un tutor (padre) concreto
    List<Competidor> findByTutorId(Integer idTutor);
}