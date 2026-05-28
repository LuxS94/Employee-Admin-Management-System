package com.example.lab.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@MappedSuperclass
@Data //integra getter setter tostring e costruttore vuoto e con parametri
public class Persona {

    @Column(nullable = false)
    @NotBlank(message = "Il campo nome non può essere vuoto!")
    private String nome;
    @Column(nullable = false)
    @NotBlank(message = "Il campo cognome non può essere vuoto!")
    private String cognome;
    @Column(name = "codice_fiscale", nullable = false, unique = true)
    @NotBlank(message = "Il campo codice fiscale non può essere vuoto!")
    private String cf;
    @Column(name = "data_di_nascita", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "La data di nascita non può essere vuota!")
    private LocalDate nascita;
}