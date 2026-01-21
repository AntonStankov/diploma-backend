package org.acme.service;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.acme.entity.User;
import java.util.Arrays;
import java.util.HashSet;

@ApplicationScoped
public class JwtService {
    
    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;
    
    public String generateToken(User user) {
        return Jwt.issuer(issuer)
                .upn(user.username)
                .groups(new HashSet<>(Arrays.asList(user.roles.split(","))))
                .claim("userId", user.id)
                .claim("email", user.email)
                .expiresIn(3600) // 1 hour
                .sign();
    }
}