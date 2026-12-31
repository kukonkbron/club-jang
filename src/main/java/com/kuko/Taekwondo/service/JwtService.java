package com.kuko.Taekwondo.service;

import com.kuko.Taekwondo.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {

	private final JwtEncoder jwtEncoder;
	private final long expiracionSegundos;

	public JwtService(JwtEncoder jwtEncoder, @Value("${jwt.expiration-seconds:28800}") long expiracionSegundos) {
		this.jwtEncoder = jwtEncoder;
		this.expiracionSegundos = expiracionSegundos;
	}

	public String generarToken(Usuario usuario) {
		Instant ahora = Instant.now();

		// Imprescindible indicar HS256; sin esto Nimbus busca una clave asimétrica RSA
		JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();

		JwtClaimsSet claims = JwtClaimsSet.builder().issuer("Taekwondo").issuedAt(ahora)
				.expiresAt(ahora.plusSeconds(expiracionSegundos)).subject(usuario.getDni())
				.claim("uid", usuario.getId()).claim("rol", usuario.getRol())
				.claim("debeCambiarPassword", usuario.isDebeCambiarPassword()).build();

		return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
	}
}