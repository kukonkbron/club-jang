package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.Competidor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompetidorRepository extends JpaRepository<Competidor, Integer> {
}