package com.example.lab.services;

import com.example.lab.entities.Dipendente;
import com.example.lab.entities.Project;
import com.example.lab.exceptions.NotFoundException;
import com.example.lab.repositories.DipendenteRepository;
import com.example.lab.repositories.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository repo;
    private final DipendenteRepository dipRepo;

    public ProjectService(ProjectRepository repo, DipendenteRepository dipRepo) {
        this.repo = repo;
        this.dipRepo = dipRepo;
    }

    public Project insertProject(Project d, List<Integer> dipendentiId) {
        Project p = new Project();
        p.setId(d.getId());
        p.setNome(d.getNome());
        p.setBudget(d.getBudget());
        p.setInizio(d.getInizio());
        p.setFine(d.getFine());
        p.setCliente(d.getCliente());
        List<Dipendente> dipendenti = dipRepo.findAllById(dipendentiId);
        p.setDipendenti(dipendenti);
        for (Dipendente c : dipendenti) {
            c.getProgetti().add(p);
        }
        return repo.save(p);
    }

    public Project updateProject(Project p, List<Integer> dipendentiId) {
        Project x = repo.findById(p.getId()).orElseThrow(() -> new NotFoundException("Progetto non trovato"));
        x.setNome(p.getNome());
        x.setBudget(p.getBudget());
        x.setInizio(p.getInizio());
        x.setFine(p.getFine());
        x.setCliente(p.getCliente());
        List<Dipendente> dipendenti = dipRepo.findAllById(dipendentiId);
        for (Dipendente d : x.getDipendenti()) {
            d.getProgetti().remove(x);
        }
        x.getDipendenti().clear();
        for (Dipendente d : dipendenti) {
            d.getProgetti().add(x);
        }
        return repo.save(x);
    }

    public List<Project> selectAll() {
        return repo.findAll();
    }

    public long listaProgetti(int id) {
        long progetti = repo.findByDipendentiId(id).stream().count();
        return progetti;

    }

    public Project findById(int id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Progetto non trovato"));
    }

    public double stipendioMedio(Project p) {
        if (p.getDipendenti().isEmpty()) {
            return 0;
        }
        double somma = 0;
        for (Dipendente d : p.getDipendenti()) {
            somma += d.getStipendio();
        }
        return somma / p.getDipendenti().size();
    }

    public void delete(Project p) {

        Project x = repo.findById(p.getId())
                .orElseThrow(() -> new NotFoundException("Progetto non trovato"));
        for (Dipendente d : x.getDipendenti()) {
            d.getProgetti().remove(x);
        }
        x.getDipendenti().clear();
        repo.delete(x);
    }
}
