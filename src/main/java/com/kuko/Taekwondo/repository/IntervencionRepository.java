package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.Intervencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IntervencionRepository extends JpaRepository<Intervencion, Integer> {
	List<Intervencion> findAllByOrderByNombreAsc();

	List<Intervencion> findByVisibleMaestroTrueOrderByNombreAsc();
}