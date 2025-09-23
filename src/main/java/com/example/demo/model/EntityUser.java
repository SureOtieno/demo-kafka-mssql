package com.example.demo.model;

import com.example.demo.utils.validators.PhoneNumber;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EntityUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Surname is required")
    private String surName;

    private String otherName;

    @NotBlank(message = "Date of birth is required")
    private String dob;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Username is required")
    @Column(unique = true, nullable = false)
    private String username;

    private String country;

    private String occupation;

    @Email(message = "Invalid email format")
    @Column(unique = true, nullable = false)
    private String email;

    @PhoneNumber
    private String phoneNumber;

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 6, max = 255, message = "Password must be at least 6 characters")
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;
}
