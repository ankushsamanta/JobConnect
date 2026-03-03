package com.jobconnect.service.Impl;

import com.jobconnect.entity.Roles;
import com.jobconnect.repository.RolesRepository;
import com.jobconnect.service.RolesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RolesServiceImpl implements RolesService {

    @Autowired
    private RolesRepository rolesRepository;

    @Override
    public Roles saveRole(Roles role) {
        return rolesRepository.save(role);
    }

    @Override
    public Optional<Roles> getRoleByName(String roleName) {
        return rolesRepository.findByRoleName(roleName);
    }

    @Override
    public List<Roles> getAllRoles() {
        return rolesRepository.findAll();
    }
}