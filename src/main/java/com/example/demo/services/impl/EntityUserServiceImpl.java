package com.example.demo.services.impl;

import com.example.demo.dto.AuthenticationResponse;
import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.model.EntityUser;
import com.example.demo.model.Role;
import com.example.demo.model.repositories.EntityUserRepository;
import com.example.demo.services.EntityUserService;
import com.example.demo.services.JWTService;
import com.example.demo.utils.ResponseUtil;
import com.example.demo.utils.constants.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class EntityUserServiceImpl implements EntityUserService {

    @Autowired
    EntityUserRepository userRepo;

    @Autowired
    private JWTService jwtService;

    private final Logger LOGGER = Logger.getLogger(String.valueOf(this.getClass()));


    private final KafkaTemplate<String, UserRequest> kafkaTemplate;
    private final KafkaTemplate<String, UserRequest.AppUserRequestLogin> loginKafkaTemplate;

    @Autowired
    AuthenticationManager authManager;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public ResponseEntity<GenericResponse<EntityUser>> register(UserRequest appUserRequest) {

        String username = appUserRequest.getUsername();
        String email = appUserRequest.getEmail();
        String password = appUserRequest.getPassword();
        String phone = appUserRequest.getPhoneNumber();
        Role role = appUserRequest.getRole();

       EntityUser usernameExists = userRepo.findByUsername(username);
        if (usernameExists != null) {
            return ResponseUtil.buildResponse(
                    HttpStatus.CONFLICT,
                    Constants.RECORD_EXISTS,
                    Constants.RECORD_EXISTS,
                    usernameExists
            );
        }

        EntityUser emailExists = userRepo.findByEmail(email);

        if (emailExists != null) {
            return ResponseUtil.buildResponse(
                    HttpStatus.CONFLICT,
                    Constants.RECORD_EXISTS,
                    Constants.RECORD_EXISTS,
                    emailExists
            );
        }


        EntityUser user = EntityUser.builder()
                .username(username)
                .email(email)
                .phoneNumber(phone)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();


        userRepo.save(user);

        CompletableFuture<SendResult<String, UserRequest>> future =kafkaTemplate.send("user_signup", appUserRequest.getUsername(), appUserRequest);

        future.whenComplete((result, e) -> {
            if (e != null) {
                LOGGER.log(Level.WARNING, "Failed to register user", e);
            } else {
                LOGGER.info("Successfully saved user to topic: " + result.getRecordMetadata().offset());
            }
        });

        return ResponseUtil.buildResponse(
                HttpStatus.CREATED,
                Constants.SUCCESS,
                Constants.SUCCESS,
                user
        );
    }

    @KafkaListener(topics = "user_signup", groupId = "user-group")
    @Transactional
    public void listenForRegistration(UserRequest userRequest) {
        try {
            LOGGER.info("Consumed signup and saved to database: " + userRequest.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save user to database", e);
        }
    }

    @Override
    public ResponseEntity<AuthenticationResponse<Object>> login(UserRequest.AppUserRequestLogin appRequest) throws Exception {
        Authentication authentication =
                authManager.authenticate(new UsernamePasswordAuthenticationToken(
                        appRequest.getUsername(),
                        appRequest.getPassword())
                );

        var user = userRepo.findByUsername(appRequest.getUsername());

        if (user == null) {
            return ResponseUtil.buildAuthResponse(
                    HttpStatus.BAD_REQUEST,
                    Constants.USER_NOT_FOUND + appRequest.getUsername() + " does not exist.",
                    Constants.USER_NOT_FOUND,
                    null,
                    null
            );
        }


        if (!authentication.isAuthenticated()) {
            throw new Exception("Unable to authenticate user");
        }

        var jwtToken = jwtService.generateToken(user);

        CompletableFuture<SendResult
                <String, UserRequest.AppUserRequestLogin>> future = loginKafkaTemplate.send("user_login", appRequest.getUsername(), appRequest);

        future.whenComplete((result, e) -> {
            if (e != null) {
                LOGGER.log(Level.WARNING, "Failed to register user", e);
            } else {
                LOGGER.info("Successfully saved user to topic: " + result.getRecordMetadata().offset());
            }
        });

        return ResponseUtil.buildAuthResponse(
                HttpStatus.OK,
                Constants.SUCCESS,
                Constants.SUCCESS,
                jwtToken,
                user
        );
    }

    @KafkaListener(topics = "user_login", groupId = "user-group")
    @Transactional
    public void listenForLogin(UserRequest.AppUserRequestLogin userRequest) {
        try {
            LOGGER.info("Consumed user login event: " + userRequest.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save mail to database", e);
        }
    }

}
