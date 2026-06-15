package com.academicplanner.service;

import java.nio.charset.StandardCharsets; import java.util.Date; import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
import com.academicplanner.model.AppUser; import io.jsonwebtoken.Claims; import io.jsonwebtoken.Jwts; import io.jsonwebtoken.security.Keys;
@Service
public class JwtService {
 private final SecretKey key; private final long expirationMs;
 public JwtService(@Value("${app.jwt.secret}")String secret,@Value("${app.jwt.expiration-ms}")long expirationMs){this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));this.expirationMs=expirationMs;}
 public String generate(AppUser user){Date now=new Date();return Jwts.builder().subject(user.getEmail()).claim("userId",user.getId()).claim("role",user.getRole()).claim("fullName",user.getFullName()).issuedAt(now).expiration(new Date(now.getTime()+expirationMs)).signWith(key).compact();}
 public Claims validate(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();}
}
