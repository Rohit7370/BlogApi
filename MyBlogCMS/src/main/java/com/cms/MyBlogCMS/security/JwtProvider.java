package com.cms.MyBlogCMS.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private Long jwtExpirationMs;

//    public String generateToken(String username) {
//        return Jwts.builder()
//                .setSubject(username)
//                .setIssuedAt(new Date())
//                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
//                .signWith(SignatureAlgorithm.HS512, jwtSecret)
//                .compact();
//    }



    //constructor and key field added later to avoid 403 only
    private final Key key;

    public JwtProvider(@Value("${jwt.secret}") String secret) {
        // Generate the key using the HS512 algorithm
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }


//added latter(2)
//    private SecretKey secretKey;
//    public JwtProvider(@Value("${jwt.secret}") String secret) {
//        byte[] decodedKey = Base64.getDecoder().decode(secret); // ✅ decode properly
//        this.secretKey = Keys.hmacShaKeyFor(decodedKey);         // ✅ secure key for HS512
//    }


//modified for avoiding 403
    public String generateToken(String username) {
//        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret); // decode base64 string to byte[]
//        SecretKey key = Keys.hmacShaKeyFor(keyBytes);             // create secure key

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key, SignatureAlgorithm.HS512)          // use secure key here....
                //.signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder()
//                .setSigningKey(jwtSecret) commented this line
                .setSigningKey(key)
                //.setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    //.setSigningKey(jwtSecret)
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            System.err.println("Invalid JWT received...: " + ex.getMessage());
            return false;
        }
    }
}

