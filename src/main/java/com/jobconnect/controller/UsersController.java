package com.jobconnect.controller;

import com.jobconnect.dto.LoginRequest;
import com.jobconnect.entity.Users;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.service.UsersService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name="User APIs")
public class UsersController {

    @Autowired
    private UsersService usersService;

    // ADMIN
    @GetMapping("/all-users")
    public ResponseEntity<List<Users>> getAllUsers(Authentication auth) {
        //String email = auth.getName();
        return ResponseEntity.ok(usersService.getAllUsers(auth));
    }

    // ADMIN
    @GetMapping("/email")
    public ResponseEntity<?> getUserByEmail(@RequestParam String value) {
        Optional<Users> user = usersService.getUserByEmail(value);
        return user.isPresent() ? ResponseEntity.ok(user.get()) : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email not found");
    }

    // USER (self) or ADMIN
    @PutMapping("/{id}")
    public ResponseEntity<Users> updateUser(@PathVariable Long id, @RequestBody Users user, Authentication auth) {

        Users updatedUser = usersService.updateUser(id, user, auth.getName());
        return ResponseEntity.ok(updatedUser);
    }

    // USER (self) or ADMIN
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id, Authentication auth) {

        usersService.deleteById(id, auth.getName());
        return ResponseEntity.ok("User deleted successfully");
    }
}






