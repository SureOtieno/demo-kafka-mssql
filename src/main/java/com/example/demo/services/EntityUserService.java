package com.example.demo.services;


import com.example.demo.dto.AuthenticationResponse;
import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.model.EntityUser;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public interface EntityUserService {
    ResponseEntity<GenericResponse<EntityUser>> register(UserRequest userRequest);
    ResponseEntity<AuthenticationResponse<Object>> login(UserRequest.AppUserRequestLogin appRequest) throws Exception;
    ResponseEntity<AuthenticationResponse<Object>> getUser(String username) throws Exception;
}
