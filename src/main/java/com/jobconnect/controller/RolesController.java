package com.jobconnect.controller;

import com.jobconnect.entity.Roles;
import com.jobconnect.service.RolesService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/roles")
@Tag(name="Roles APIs")
public class RolesController {

    @Autowired
    private RolesService rolesService;

    @PostMapping
    public ResponseEntity<Roles> createRole(@RequestBody Roles role) {
        Roles savedRole = rolesService.saveRole(role);
        return ResponseEntity.ok(savedRole);
    }

    @GetMapping("/{roleName}")
    public ResponseEntity<Roles> getRole(@PathVariable String roleName) {
        Optional<Roles> role = rolesService.getRoleByName(roleName);
        return role.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Roles>> getAllRoles() {
        return ResponseEntity.ok(rolesService.getAllRoles());
    }
}