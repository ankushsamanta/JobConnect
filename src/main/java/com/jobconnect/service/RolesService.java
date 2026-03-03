package com.jobconnect.service;

import com.jobconnect.entity.Roles;
import java.util.List;
import java.util.Optional;

public interface RolesService {
    Roles saveRole(Roles role);
    Optional<Roles> getRoleByName(String roleName);
    List<Roles> getAllRoles();
}