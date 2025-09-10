package com.example.demo.controllers;


import com.example.demo.configs.AuthenticationResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.services.EntityUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    EntityUserService entityUserService;

    @PostMapping("/signup")
    public ResponseEntity<Object> registerUser(@RequestBody UserRequest userRequest){
        return entityUserService.register(userRequest);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> loginUser(@RequestBody UserRequest.AppUserRequestLogin userRequest) throws Exception{
        return ResponseEntity.ok(entityUserService.login(userRequest));
    }

}
