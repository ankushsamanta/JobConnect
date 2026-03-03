package com.jobconnect.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class RegisterRequest {

    private String name;

    @NotBlank
    @Email
    private String email;

    private String password;

    private Set<String> roles;

}
