package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.ContenidoCarpeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContenidoCarpetaRepository extends JpaRepository<ContenidoCarpeta, Integer> {
	List<ContenidoCarpeta> findByCarpetaIdOrderByFechaActualizacionDesc(Integer idCarpeta);
}