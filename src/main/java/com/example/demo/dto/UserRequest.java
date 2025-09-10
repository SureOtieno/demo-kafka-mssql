package com.example.demo.dto;

import com.example.demo.model.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Data
@RequiredArgsConstructor
public class UserRequest {
    private String username;
    private String email;
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Data
    @Builder
    @RequiredArgsConstructor
    public static class AppUserRequestLogin {
        @NonNull
        private String username;
        @NonNull
        private String password;

    }
}
