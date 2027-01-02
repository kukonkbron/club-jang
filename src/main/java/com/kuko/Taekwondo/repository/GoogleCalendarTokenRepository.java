package com.kuko.Taekwondo.repository;

import com.kuko.Taekwondo.model.GoogleCalendarToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GoogleCalendarTokenRepository extends JpaRepository<GoogleCalendarToken, Integer> {
	Optional<GoogleCalendarToken> findByUsuarioDni(String dni);

	void deleteByUsuarioDni(String dni);
}