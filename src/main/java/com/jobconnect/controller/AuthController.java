package com.jobconnect.controller;

import com.jobconnect.dto.JwtResponse;
import com.jobconnect.dto.LoginRequest;
import com.jobconnect.dto.RegisterRequest;
import com.jobconnect.dto.UserResponse;
import com.jobconnect.entity.Roles;
import com.jobconnect.entity.Users;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.security.JwtUtil;
import com.jobconnect.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
@Tag(name="Auth APIs")
public class AuthController {



    @Autowired
    private AuthService authService;

    //user login
    @PostMapping("/login")
    public JwtResponse login(@RequestBody LoginRequest request) {
        return authService.loginUser(request);
    }

    //register user
    @PostMapping("/register")
    public UserResponse register(@RequestBody RegisterRequest request) {
        Users user = authService.registerUser(request);

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRoles(user.getRoles()
                .stream()
                .map(Roles::getRoleName)   // 👈 converting this enum to string
                .collect(Collectors.toSet())
        );
        return response;
    }




}
