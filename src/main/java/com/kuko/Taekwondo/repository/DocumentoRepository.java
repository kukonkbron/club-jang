package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Integer> {
	List<Documento> findByContenidoCarpetaIdOrderByFechaSubidaDesc(Integer idContenido);
}