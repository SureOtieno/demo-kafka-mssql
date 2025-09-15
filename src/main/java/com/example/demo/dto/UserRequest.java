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
    private String phoneNumber;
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
}
