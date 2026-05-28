package com.example.lab.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Progetti")
@Data
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    @NotBlank(message = "Il campo nome non può essere vuoto!")
    private String nome;
    @Column(nullable = false)
    @NotNull(message = "Il campo budget non può essere vuoto!")
    @DecimalMin(value = "1")
    private double budget;
    @Column(nullable = false)
    @NotNull(message = "La data di inizio non può essere vuota!")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate inizio;
    @Column(nullable = false)
    @NotNull(message = "La data di fine non può essere vuota!")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fine;
    @Column(nullable = false)
    @NotBlank(message = "Il campo cliente non può essere vuoto!")
    private String cliente;
    @ManyToMany(mappedBy = "progetti")
    private List<Dipendente> dipendenti = new ArrayList<>();

}
