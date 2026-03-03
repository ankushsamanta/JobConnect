package com.jobconnect.controller;



import com.jobconnect.service.UsersService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@Tag(name="Admin APIs")
public class AdminController {

    @Autowired
    private UsersService usersService;

    @GetMapping
    public String admin(Authentication auth) {
        if (!usersService.isAdmin(auth.getName())) {
            throw new RuntimeException("Admin access only");
        }
        return "ADMIN OK";
    }
}
