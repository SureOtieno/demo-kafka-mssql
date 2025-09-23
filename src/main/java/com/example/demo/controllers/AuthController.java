package com.example.demo.controllers;


import com.example.demo.dto.AuthenticationResponse;
import com.example.demo.dto.GenericResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.model.EntityUser;
import com.example.demo.services.EntityUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    EntityUserService entityUserService;

    @PostMapping("/signup")
    public ResponseEntity<GenericResponse<EntityUser>> registerUser(@RequestBody UserRequest userRequest){
        return entityUserService.register(userRequest);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse<Object>> loginUser(@RequestBody UserRequest.AppUserRequestLogin userRequest) throws Exception{
        return entityUserService.login(userRequest);
    }

    @GetMapping("get_user/{username}")
    public ResponseEntity<AuthenticationResponse<Object>> fetchUser(@PathVariable String username) throws Exception{
        return entityUserService.getUser(username);
    }

}
