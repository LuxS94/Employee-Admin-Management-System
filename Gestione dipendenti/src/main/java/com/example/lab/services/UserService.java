package com.example.lab.services;

import com.example.lab.entities.User;
import com.example.lab.exceptions.NotFoundException;
import com.example.lab.repositories.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    public User create(User u) {
        return repo.save(u);
    }

    public void Delete(User u) {
        repo.delete(u);
    }

    public User findById(int id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("User non trovato"));
    }

    public User findByEmail(String email) {
        return repo.findByEmail(email).orElseThrow(() -> new NotFoundException("User non trovato"));
    }
}
