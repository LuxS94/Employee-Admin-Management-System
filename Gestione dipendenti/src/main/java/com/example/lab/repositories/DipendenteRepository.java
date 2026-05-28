package com.example.lab.repositories;

import com.example.lab.entities.Dipendente;
import com.example.lab.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DipendenteRepository extends JpaRepository<Dipendente, Integer> {
    Optional<Dipendente> findByUser(User user);

    Dipendente findByUser_Email(String email);

    List<Dipendente> findByNascitaBetween(LocalDate inizio, LocalDate fine);

    List<Dipendente> findByProgettiId(int idProject);
}
