package com.example.lab.services;

import com.example.lab.entities.Dipendente;
import com.example.lab.entities.User;
import com.example.lab.exceptions.NotFoundException;
import com.example.lab.repositories.DipendenteRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DipendenteService {
    private final DipendenteRepository repo;


    public DipendenteService(DipendenteRepository repo) {
        this.repo = repo;

    }

    public Dipendente insertDipendente(Dipendente d) {
        return repo.save(d);
    }

    public List<Dipendente> selectAll() {
        return repo.findAll();

    }

    public void delete(Dipendente p) {
        repo.delete(p);
    }

    public Dipendente findById(int id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Dipendente non trovato"));
    }

    public Dipendente findByUser(User user) {
        return repo.findByUser(user).orElseThrow(() -> new NotFoundException("Dipendente non trovato"));
    }

//    public List<Dipendente> findByAge(int age) {
//        List<Dipendente> trovati = new ArrayList<>();
//        int annoNascita = LocalDate.now().getYear() - age;
//        LocalDate inizio = LocalDate.of(annoNascita - 1, 1, 1);
//        LocalDate fine = LocalDate.of(annoNascita, 12, 31);
//        List<Dipendente> d = repo.findByNascitaBetween(inizio, fine);
//        for (Dipendente x : d) {
//            if (LocalDate.now().minusYears(age).isAfter(x.getNascita())) {
//                trovati.add(x);
//            }
//        }
//        return trovati;
//    }

    public Dipendente searchByUser_Email(String email) {
        return repo.findByUser_Email(email);
    }

    public long listaProgetti(int id) {
        return repo.findByProgettiId(id).stream().count();
    }

    public List<Dipendente> findAllById(List<Integer> dipendentiId) {
        List<Dipendente> dipendenti = new ArrayList<>();
        return dipendenti = findAllById(dipendentiId);
    }
}
