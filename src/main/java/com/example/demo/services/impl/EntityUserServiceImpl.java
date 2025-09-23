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

        try {
            String surName = appUserRequest.getSurName();
            String firstName = appUserRequest.getFirstName();
            String otherName = appUserRequest.getOtherName();
            String occupation = appUserRequest.getOccupation();
            String email = appUserRequest.getEmail();
            String dob = appUserRequest.getDob();
            String address = appUserRequest.getAddress();
            String country = appUserRequest.getCountry();
            String password = appUserRequest.getPassword();
            String phone = appUserRequest.getPhone();
            Role role = appUserRequest.getRole();

            EntityUser usernameExists = userRepo.findByUsername(email);
            if (usernameExists != null) {
                return ResponseUtil.buildResponse(
                        HttpStatus.CONFLICT,
                        Constants.RECORD_EXISTS,
                        Constants.RECORD_EXISTS,
                        usernameExists
                );
            }
//
//            EntityUser emailExists = userRepo.findByEmail(email);
//
//            if (emailExists != null) {
//                return ResponseUtil.buildResponse(
//                        HttpStatus.CONFLICT,
//                        Constants.RECORD_EXISTS,
//                        Constants.RECORD_EXISTS,
//                        emailExists
//                );
//            }


            EntityUser user = EntityUser.builder()
                    .firstName(firstName)
                    .surName(surName)
                    .otherName(otherName)
                    .dob(dob)
                    .address(address)
                    .country(country)
                    .occupation(occupation)
                    .email(email)
                    .username(email)
                    .phoneNumber(phone)
                    .password(passwordEncoder.encode(password))
                    .role(role)
                    .build();


            userRepo.save(user);

            CompletableFuture<SendResult<String, UserRequest>> future =kafkaTemplate.send("user_signup", appUserRequest.getEmail(), appUserRequest);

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
        } catch (Exception e) {
            return ResponseUtil.buildResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    Constants.FAILED + "Registration failed. Please try again",
                    Constants.FAILED + "Registration failed. Please try again" + e,
                    null
            );
        }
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
        try {
            Authentication authentication =
                    authManager.authenticate(new UsernamePasswordAuthenticationToken(
                            appRequest.getUsername(),
                            appRequest.getPassword())
                    );

            if (authentication == null) {
                return ResponseUtil.buildAuthResponse(
                        HttpStatus.BAD_REQUEST,
                        Constants.AUTH_FAILED,
                        Constants.AUTH_FAILED,
                        null,
                        appRequest.getUsername()
                );
            }

            EntityUser user = userRepo.findByUsername(appRequest.getUsername());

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
        } catch (Exception e) {
            return ResponseUtil.buildAuthResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    Constants.AUTH_FAILED + " User login was unsuccessful.",
                    Constants.AUTH_FAILED + " User login was unsuccessful." + e,
                    null,
                    null
            );
        }
    }

    @Override
    public ResponseEntity<AuthenticationResponse<Object>> getUser(String username) throws Exception {
        try {
            EntityUser user = userRepo.findByUsername(username);
            if (user == null) {
                return ResponseUtil.buildAuthResponse(
                        HttpStatus.NOT_FOUND,
                        Constants.USER_NOT_FOUND,
                        Constants.USER_NOT_FOUND,
                        null,
                        null
                );
            }
            return ResponseUtil.buildAuthResponse(
                    HttpStatus.OK,
                    Constants.SUCCESS,
                    Constants.SUCCESS,
                    null,
                    user
            );
        }catch (Exception e) {
            return ResponseUtil.buildAuthResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    Constants.FAILED + "An unexpected error occured",
                    Constants.FAILED + e,
                    null,
                    e

            );
        }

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
