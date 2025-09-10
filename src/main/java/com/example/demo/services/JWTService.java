package com.example.demo.services;

import com.example.demo.model.EntityUser;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Map;

public interface JWTService {

    String generateToken(EntityUser appUser);

    String generateToken(
            Map<String, Object> claims,
            EntityUser appUser);

    String extractUserName(String jwtToken);


    boolean isValidToken(String jwtToken, UserDetails userDetails);
}