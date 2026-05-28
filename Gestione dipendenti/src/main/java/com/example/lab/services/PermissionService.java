package com.example.lab.services;

import com.example.lab.entities.Permission;
import com.example.lab.repositories.PermissionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermissionService {
    private final PermissionRepository repo;

    public PermissionService(PermissionRepository repo) {
        this.repo = repo;
    }

    public long count() {
        return repo.count();
    }

    public Permission save(Permission p) {
        return repo.save(p);
    }

    public List<Permission> findAll() {
        return repo.findAll();
    }
}
