package com.example.demo.services.impl;

import com.example.demo.configs.AuthenticationResponse;
import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.model.EntityUser;
import com.example.demo.model.repositories.EntityUserRepository;
import com.example.demo.services.EntityUserService;
import com.example.demo.services.JWTService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class EntityUserServiceImpl implements EntityUserService {

    @Autowired
    EntityUserRepository userRepo;

    @Autowired
    private JWTService jwtService;

    @Autowired
    AuthenticationManager authManager;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public ResponseEntity<Object> register(UserRequest appUserRequest) {
       EntityUser appUser = userRepo.findByUsername(appUserRequest.getUsername());
        if (appUser != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists");
        }

        EntityUser user = EntityUser.builder()
                .username(appUserRequest.getUsername())
                .email(appUserRequest.getEmail())
                .password(passwordEncoder.encode(appUserRequest.getPassword()))
                .role(appUserRequest.getRole())
                .build();


        userRepo.save(user);

//        var jwtToken = jwtService.generateToken(user);

        return ResponseEntity.ok(GenericResponse.builder()
                .data(user)
                .status(HttpStatus.CREATED.value())
                .message("User registered successfully")
                .build());
    }

    @Override
    public AuthenticationResponse login(UserRequest.AppUserRequestLogin appRequest) throws Exception {
        Authentication authentication =
                authManager.authenticate(new UsernamePasswordAuthenticationToken(
                        appRequest.getUsername(),
                        appRequest.getPassword())
                );

        var user = userRepo.findByUsername(appRequest.getUsername());

        if (user == null) {
            return AuthenticationResponse.builder()
                    .token("User not Found")
                    .build();
        }


        if (!authentication.isAuthenticated()) {
            throw new Exception("Unable to authenticate user");
        }

        var jwtToken = jwtService.generateToken(user);

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

}
