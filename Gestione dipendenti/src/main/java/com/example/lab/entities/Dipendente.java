package com.example.lab.entities;

import com.example.lab.utils.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Dipendenti")
@Data
public class Dipendente extends Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "stipendio", nullable = false)
    @DecimalMin(value = "0.0", message = "lo stipendio deve essere > 0")
    private double stipendio;
    @Column(name = "data_assunzione", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "La data di assunzione non può essere vuota!")
    private LocalDate assunzione;
    @Column(name = "ruolo", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Il ruolo non può essere nullo!")
    private Role ruolo;
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user", nullable = false, foreignKey = @ForeignKey(name = "dipendente_user"))
    @JsonIgnore
    private User user;
    @ManyToMany
    @JoinTable(name = "dipendenti_progetti", joinColumns = @JoinColumn(name = "id_dipendente"), inverseJoinColumns = @JoinColumn(name = "id_progetto"))
    private List<Project> progetti = new ArrayList<>();
}
