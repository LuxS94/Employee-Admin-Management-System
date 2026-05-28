package com.example.lab.controller;

import com.example.lab.entities.Dipendente;
import com.example.lab.entities.User;
import com.example.lab.services.DipendenteService;
import com.example.lab.services.PermissionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
public class UserController {

    private final DipendenteService dipService;
    private final PermissionService perService;
    private final PasswordEncoder passwordEncoder;
    private final PermissionService ps;

    public UserController(DipendenteService dipService, PermissionService perService, PasswordEncoder passwordEncoder, PermissionService ps) {
        this.dipService = dipService;
        this.perService = perService;
        this.passwordEncoder = passwordEncoder;
        this.ps = ps;
    }

    @GetMapping("/dipview")
    public String showDip(@AuthenticationPrincipal User u, Model model) {
        Dipendente d = dipService.searchByUser_Email(u.getEmail());
        model.addAttribute("item", d);
        model.addAttribute("currentId", d.getId());
        return "dipview";
    }

    //_____________________________________MODIFICA_________________________________________________________________________
    @GetMapping("/editprofile")
    public String showEditForm(@AuthenticationPrincipal User u, Model model) {
        model.addAttribute("mode", "update");
        Dipendente d = dipService.searchByUser_Email(u.getEmail());
        if (d == null) {
            model.addAttribute("msg", "Anagrafica dipendente non trovata.");
            return "home";
        }
        model.addAttribute("d", d);
        model.addAttribute("mode", "update");
        model.addAttribute("permessi", ps.findAll());
        return "form";
    }

    @PostMapping("{id}/updateprofile")
    public String updateProfile(@AuthenticationPrincipal User u,
                                @Validated @ModelAttribute("d") Dipendente d, BindingResult result) {
        Dipendente dipendenteEsistente = dipService.searchByUser_Email(u.getEmail());
        String passwordInserita = d.getUser().getPassword();
        if (passwordInserita != null && !passwordInserita.trim().isEmpty()) {
            d.getUser().setPassword(passwordEncoder.encode(passwordInserita));
        } else {
            d.getUser().setPassword(dipendenteEsistente.getUser().getPassword());
        }
        dipService.insertDipendente(d);
        return "redirect:/user/dipview";
    }
}
