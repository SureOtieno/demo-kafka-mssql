package com.example.demo.dto;

import com.example.demo.model.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@RequiredArgsConstructor
public class UserRequest {
    private String firstName;
    private String surName;
    private String otherName;
    private String dob;
    private String country;
    private String address;
    private String email;
    private String phone;
    private String occupation;
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AppUserRequestLogin {
        @NonNull
        private String username;
        @NonNull
        private String password;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class GetAppUserRequest {
        @NonNull
        private String username;

    }
}
