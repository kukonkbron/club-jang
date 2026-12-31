package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.Carpeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarpetaRepository extends JpaRepository<Carpeta, Integer> {
	List<Carpeta> findByAmbitoAndCompetidorIsNullOrderByOrdenAscNombreAsc(String ambito);

	List<Carpeta> findByAmbitoAndCompetidorIsNullAndVisibleMaestroTrueOrderByOrdenAscNombreAsc(String ambito);

	List<Carpeta> findByCompetidorIdOrderByOrdenAscNombreAsc(Integer idCompetidor);

	List<Carpeta> findByCompetidorIdAndVisibleMaestroTrueOrderByOrdenAscNombreAsc(Integer idCompetidor);
}