package com.example.lab.exceptions;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

//centralizzo gestione di tutte le eccezioni
@ControllerAdvice
public class GlobalExceptionsHandler {
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handlerDataIntegrityViolationException(DataIntegrityViolationException e, Model model) {
        model.addAttribute("msg", "Inserimento non avvenuto!" + e.getMessage());
        return "error";
    }
}
