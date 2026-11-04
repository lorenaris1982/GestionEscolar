
package ar.codigomariano.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;

@Service
public class JwtService {

	@Value("${JWT_SECRET}")
	private String secretKey;

	private SecretKey getKey() {
	    return Keys.hmacShaKeyFor(
	            Decoders.BASE64.decode(secretKey)
	    );
	}

    public String generarToken(UserDetails userDetails) {
        long ahora = System.currentTimeMillis();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + 1000 * 60 * 60))
                .signWith(getKey())
                .compact();
    }
    

public io.jsonwebtoken.Claims validarToken(String token) {
    return io.jsonwebtoken.Jwts.parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
}

}

