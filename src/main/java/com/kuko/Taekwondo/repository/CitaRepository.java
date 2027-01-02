package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer> {
	List<Cita> findAllByOrderByFechaInicioAsc();

	List<Cita> findByFechaInicioBetweenOrderByFechaInicioAsc(LocalDateTime inicio, LocalDateTime fin);

	List<Cita> findByCompetidorIdOrderByFechaInicioAsc(Integer idCompetidor);

	List<Cita> findByGoogleEventIdIsNullOrderByFechaInicioAsc();
}