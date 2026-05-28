package com.example.lab.entities;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private int id;
    @Column(nullable = false, unique = true)
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    @NotBlank(message = "Il campo email non può essere vuoto!")
    @EqualsAndHashCode.Include
    private String email;
    @Column(nullable = false, unique = true)
    @NotBlank(message = "Il campo username non può essere vuoto!")
    @EqualsAndHashCode.Include
    private String username;
    @Column(nullable = false)
    @NotBlank(message = "Il campo password non può essere vuoto!")
    @EqualsAndHashCode.Include
    private String password;
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private Dipendente dipendente;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_permesso", nullable = false)
    @Valid
    @NotNull(message = "il permesso è obbligatorio!")
    private Permission permission;


    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (this.permission == null || this.permission.getType() == null) {
            return List.of();
        }
        String role = "ROLE_" + this.permission.getType().name();
        return List.of(new SimpleGrantedAuthority(role));
    }
}
