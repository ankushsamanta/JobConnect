package com.jobconnect.service;

import com.jobconnect.dto.JwtResponse;
import com.jobconnect.dto.LoginRequest;
import com.jobconnect.dto.RegisterRequest;
import com.jobconnect.dto.UserResponse;
import com.jobconnect.entity.Users;


public interface AuthService {
    Users registerUser(RegisterRequest request);
    JwtResponse loginUser(LoginRequest request);
}
