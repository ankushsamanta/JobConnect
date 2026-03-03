package com.jobconnect.service.Impl;

import com.jobconnect.entity.Roles;
import com.jobconnect.entity.Users;
import com.jobconnect.exception.AuthorizationException;
import com.jobconnect.repository.RolesRepository;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.service.UsersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@Slf4j
public class UsersServiceImpl implements UsersService {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public boolean isAdmin(String requesterEmail) {
        Users requester = usersRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = requester.getRoles()
                .stream()
                .anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));

        return isAdmin;
    }

    // ADMIN
    @Override
    public Optional<Users> getUserByEmail(String email) {
        return usersRepository.findByEmail(email);
    }

    @Override
    public Users getUsersById(Long id) {
        return usersRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ADMIN
    @Override
    public List<Users> getAllUsers(Authentication auth) {

        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new RuntimeException("Access Denied. Only Admin can view all users.");
        }

        return usersRepository.findAll();
    }

    // USER (self) or ADMIN
    @Override
    public Users updateUser(Long userId, Users updatedUser, String requesterEmail) {

        Users targetUser = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Users requester = usersRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new RuntimeException("Requester not found"));

        boolean isAdmin = requester.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));

        boolean isSelf = requester.getId().equals(userId);

        if (!isAdmin && !isSelf) {
            log.warn("Unauthorized update attempt: targetUserId={}, requesterId={}",
                    userId, requester.getId());
            throw new AuthorizationException("You are not allowed to update this user");
        }
        targetUser.setName(updatedUser.getName());
        targetUser.setEmail(updatedUser.getEmail());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            targetUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        log.info("User {} updated successfully by requester {}", userId, requester.getId());
        return usersRepository.save(targetUser);
    }

    // ADMIN or USER (self)
    @Override
    public boolean deleteById(Long userId, String requesterEmail) {

        Users targetUser = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Users requester = usersRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new RuntimeException("Requester not found"));

        boolean isAdmin = requester.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));

        boolean isSelf = requester.getId().equals(userId);

        if (!isAdmin && !isSelf) {
            log.warn("Unauthorized delete attempt: targetUserId={}, requesterId={}",
                    userId, requester.getId());
            throw new AuthorizationException("You are not allowed to delete this user");
        }

        usersRepository.delete(targetUser);
        log.info("User {} deleted successfully by requester {}", userId, requester.getId());
        return true;
    }

    @Override
    public Long getUserIdByEmail(String email) {
        return usersRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found")).getId();
    }
}