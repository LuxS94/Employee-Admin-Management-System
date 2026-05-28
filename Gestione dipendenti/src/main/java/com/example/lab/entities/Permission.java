package com.example.lab.entities;

import com.example.lab.utils.PermissionType;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Set;

@Entity
@Table(name = "permission")
@Data
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Enumerated(EnumType.STRING)
    @Column(name = "permission_type", nullable = false)
    private PermissionType type;
    @OneToMany(mappedBy = "permission")
    private Set<User> users;

}