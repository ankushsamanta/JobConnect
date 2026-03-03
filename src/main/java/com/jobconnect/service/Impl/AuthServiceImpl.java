package com.jobconnect.service.Impl;

import com.jobconnect.dto.JwtResponse;
import com.jobconnect.dto.LoginRequest;
import com.jobconnect.dto.RegisterRequest;
import com.jobconnect.entity.Roles;
import com.jobconnect.entity.Users;
import com.jobconnect.enums.AuthProvider;
import com.jobconnect.repository.RolesRepository;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.security.JwtUtil;
import com.jobconnect.service.AuthService;
import com.jobconnect.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private RolesRepository rolesRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;


    @Autowired
    private PasswordEncoder passwordEncoder;
    // private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();//added newly on 11 August

    @Override
    public Users registerUser(RegisterRequest request) {
        if (usersRepository.findByEmail(request.getEmail()).isPresent()) {
            log.warn("Registration attempt with existing email {}", request.getEmail());
            throw new RuntimeException("Email " + request.getEmail() + " already exists");
        }

        Users newUser = new Users();
        newUser.setName(request.getName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setAuth_provider(AuthProvider.LOCAL);

        Set<Roles> userRoles = new HashSet<>();

        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            Roles userRole = rolesRepository.findByRoleName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));
            userRoles.add(userRole); // here assigning the default role as USER
        } else {

            for (String roleName : request.getRoles()) {
                Roles role = rolesRepository.findByRoleName(roleName)
                        .orElseThrow(() -> new RuntimeException(roleName + " not found"));
                userRoles.add(role); //here assigning the default role as per request
            }
        }

        newUser.setRoles(userRoles);
        Users savedUser = usersRepository.save(newUser);
        log.info("User registered successfully with email {}", newUser.getEmail());
        emailService.sendWelcomeMail(newUser.getEmail(),
                "Welcome to JobConnect",
                "Hi " + newUser.getName() + ",\n\n" +
                        "Welcome back to JobConnect!\n" +
                        "You have successfully logged into your account.\n\n" +
                        "Happy job hunting \n\n" +
                        "Regards,\n" +
                        "JobConnect Team");

        return savedUser;
    }


    @Override
    public JwtResponse loginUser(LoginRequest request) {

        Users user = usersRepository.findByEmail(request.getEmail()).orElseThrow(() -> new RuntimeException("User not found"));

        if(user.getAuth_provider() == AuthProvider.GOOGLE)
        {
            throw new RuntimeException("Login using google");
        }
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch(Exception e)
        {
            log.warn("Failed login attempt for email {}", request.getEmail());
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new JwtResponse(token, user.getEmail());
    }


}
