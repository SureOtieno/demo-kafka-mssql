package com.example.demo.services;


import com.example.demo.configs.AuthenticationResponse;
import com.example.demo.dto.UserRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public interface EntityUserService {
    ResponseEntity<Object> register(UserRequest userRequest);
    AuthenticationResponse login(UserRequest.AppUserRequestLogin appRequest) throws Exception;
}
