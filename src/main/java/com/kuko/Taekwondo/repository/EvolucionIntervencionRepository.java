package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.EvolucionIntervencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvolucionIntervencionRepository extends JpaRepository<EvolucionIntervencion, Integer> {
	List<EvolucionIntervencion> findByCompetidorIdOrderByFechaDesc(Integer idCompetidor);

	List<EvolucionIntervencion> findAllByOrderByFechaDescIdDesc();
}