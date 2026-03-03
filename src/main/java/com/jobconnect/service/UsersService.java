package com.jobconnect.service;

import com.jobconnect.entity.Users;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;



public interface UsersService {

    boolean isAdmin(String requesterEmail);
    Optional<Users> getUserByEmail(String email);
    Users getUsersById(Long id);
    List<Users> getAllUsers(Authentication auth);
    Users updateUser(Long userId, Users updatedUser, String requesterEmail);
    public boolean deleteById(Long userId,String requesterEmail);

    Long getUserIdByEmail(String email);
}
