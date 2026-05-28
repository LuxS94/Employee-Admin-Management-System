package com.example.lab.controller;

import com.example.lab.entities.Dipendente;
import com.example.lab.entities.Permission;
import com.example.lab.entities.Project;
import com.example.lab.services.DipendenteService;
import com.example.lab.services.PermissionService;
import com.example.lab.services.ProjectService;
import com.example.lab.services.UserService;
import com.example.lab.utils.PermissionType;
import com.example.lab.utils.Role;
import com.example.lab.utils.ValidationUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@org.springframework.stereotype.Controller
public class Controller {
    private final DipendenteService service;
    private final UserService us;
    private final PermissionService ps;
    private final BCryptPasswordEncoder passwordEncoder;
    private final ProjectService pro;

    public Controller(DipendenteService service, UserService us, PermissionService ps, BCryptPasswordEncoder passwordEncoder, ProjectService pro) {
        this.service = service;
        this.us = us;
        this.ps = ps;
        this.passwordEncoder = passwordEncoder;
        this.pro = pro;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:home";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/registerV")
    public String registerV(Model model) {
        model.addAttribute("d", new Dipendente());
        model.addAttribute("mode", "create");
        model.addAttribute("permessi", ps.findAll());
        return "register"; // richiamo la view la pag form.html
    }

    @PostMapping("/register")
    public String register(@Validated @ModelAttribute("d") Dipendente d, BindingResult result, Model model) {
        if (!ValidationUtils.isMaggiorenne(d.getNascita())) {
            result.rejectValue("nascita", "error.eta", "Devi avere almeno 18 anni!");

        }
        if (result.hasErrors()) {
            String msg = result.getAllErrors()
                    .stream()
                    .map(e -> e.getDefaultMessage())
                    .reduce((a, b) -> a + " , " + b)
                    .orElse("Errore di validazione");
            model.addAttribute("msg", msg);
            return "error";
        }
        d.getUser().setPassword(passwordEncoder.encode(d.getUser().getPassword()));//cripto password
        Dipendente a = service.insertDipendente(d);
        model.addAttribute("dip", a);
        return "home";
    }

    @GetMapping("/gestione")
    public String selectAll(@RequestParam(required = false) Double stipendio,
                            @RequestParam(required = false) Role ruolo, @RequestParam(required = false) Integer age, Model model, Authentication authentication) {
        List<Dipendente> dipendenti = service.selectAll();
        String usernameLoggato = authentication.getName();
        dipendenti = dipendenti.stream()
                .filter(d -> !d.getUser().getUsername().equals(usernameLoggato))
                .toList();
        Map<Integer, Long> progetti = new HashMap<>();
        if (age != null) {
            LocalDate soglia = LocalDate.now().minusYears(age);
            dipendenti = dipendenti.stream()
                    .filter(d -> d.getNascita().isBefore(soglia) || d.getNascita().isEqual(soglia))
                    .toList();
        }
        if (stipendio != null) {
            dipendenti = dipendenti.stream()
                    .filter(d -> d.getStipendio() >= stipendio)
                    .toList();
        }
        if (ruolo != null) {
            dipendenti = dipendenti.stream()
                    .filter(d -> d.getRuolo() == ruolo)
                    .toList();
        }
        for (Dipendente d : dipendenti) {
            long nProgetti = pro.listaProgetti(d.getId());
            progetti.put(d.getId(), nProgetti); //mi porto id dipendente e il suo num di progetti

        }
        model.addAttribute("items", dipendenti);
        model.addAttribute("progetti", progetti);

        return "gestione";
    }

    @GetMapping("/delete")
    public String delete(Model model, @RequestParam("id") int id)//recupero id da url
    {
        Dipendente p = service.findById(id);
        service.delete(p);
        model.addAttribute("items", service.selectAll());
        return "gestione";
    }

    //_____________MODIFICA___________________________________________________________________________________
    @GetMapping("/update")
    public String update(Model model, @RequestParam("id") int id) {
        model.addAttribute("mode", "update");
        Dipendente p = service.findById(id);
        model.addAttribute("d", p);
        model.addAttribute("permessi", ps.findAll());
        return "form";
    }

    @PostMapping("{id}/modifica")
    public String modifica(Model model, @Validated @ModelAttribute("d") Dipendente d, BindingResult result) {
        Dipendente x = service.findById(d.getId());
        String passwordInserita = d.getUser().getPassword();
        if (passwordInserita != null && !passwordInserita.trim().isEmpty()) {
            d.getUser().setPassword(passwordEncoder.encode(passwordInserita));
        } else {
            d.getUser().setPassword(x.getUser().getPassword());
        }
        if (!ValidationUtils.isMaggiorenne(d.getNascita())) {
            result.rejectValue("nascita", "nascita.error", "Devi essere maggiorenne");
        }
        if (result.hasErrors()) {
            String msg = result.getAllErrors()
                    .stream()
                    .map(e -> e.getDefaultMessage())
                    .reduce((a, b) -> a + " , " + b)
                    .orElse("Errore di validazione");
            model.addAttribute("msg", msg);
            return "error";
        }
        service.insertDipendente(d);
        return "redirect:/gestione";
    }

    //_______________PROGETTI____________________________________________________________________
    @GetMapping("/viewProgetti")
    public String viewProgetti(Model model) {
        List<Project> progetti = pro.selectAll();
        Map<Integer, Double> mediaStipendi = new HashMap<>();
        for (Project p : progetti) {
            mediaStipendi.put(p.getId(), pro.stipendioMedio(p));
        }
        model.addAttribute("progetti", progetti);
        model.addAttribute("mediaStipendi", mediaStipendi);
        return "gestioneProgetti";
    }

    @GetMapping("/insertProgetto")
    public String insertProgetto(Model model) {
        model.addAttribute("p", new Project());
        model.addAttribute("mode", "create");
        model.addAttribute("dipendenti", service.selectAll());
        return "formP";
    }

    @PostMapping("/insertProgetto")
    public String insertProject(@Validated @ModelAttribute("p") Project p, @RequestParam(required = false, defaultValue = "") List<Integer> dipendentiId, BindingResult result, Model model) {
        if (p.getInizio().isAfter(LocalDate.now())) {
            result.rejectValue("inizio", "error.inizio", "la data di inizio non può essere nel futuro");
        }
        if (p.getFine().isBefore(LocalDate.now())) {
            result.rejectValue("inizio", "error.inizio", "la data di fine non può essere prima di oggi");
        }
        if (p.getFine().isBefore(p.getInizio())) {
            result.rejectValue("inizio", "error.inizio", "la data di fine non può essere inferiore a quella di inizio");
        }
        if (result.hasErrors()) {
            String msg = result.getAllErrors()
                    .stream()
                    .map(e -> e.getDefaultMessage())
                    .reduce((a, b) -> a + " , " + b)
                    .orElse("Errore di validazione");
            model.addAttribute("msg", msg);
            return "error";
        }
        pro.insertProject(p, dipendentiId);
        List<Project> progetti = pro.selectAll();
        model.addAttribute("progetti", progetti);
        return "redirect:/viewProgetti";
    }

    @GetMapping("/deleteP")
    public String deleteP(Model model, @RequestParam("id") int id) {
        Project p = pro.findById(id);
        pro.delete(p);
        List<Project> progetti = pro.selectAll();
        model.addAttribute("progetti", progetti);
        return "redirect:/viewProgetti";
    }

    @GetMapping("/updateP")
    public String updateP(Model model, @RequestParam("id") int id) {
        model.addAttribute("mode", "update");
        Project p = pro.findById(id);
        model.addAttribute("p", p);
        model.addAttribute("dipendenti", service.selectAll());
        return "formP";
    }

    @PostMapping("/modificaP")
    public String modificaP(@Validated @ModelAttribute("p") Project p, BindingResult result, @RequestParam(required = false, defaultValue = "") List<Integer> dipendentiId, Model model) {
        model.addAttribute("dipendenti", service.selectAll());

        if (p.getInizio().isAfter(LocalDate.now())) {
            result.rejectValue("inizio", "error.inizio", "la data di inizio non può essere nel futuro");

        }
        if (p.getFine().isBefore(LocalDate.now())) {
            result.rejectValue("inizio", "error.inizio", "la data di fine non può essere prima di oggi");

        }
        if (p.getFine().isBefore(p.getInizio())) {
            result.rejectValue("inizio", "error.inizio", "la data di fine non può essere inferiore a quella di inizio");
        }
        if (result.hasErrors()) {
            String msg = result.getAllErrors()
                    .stream()
                    .map(e -> e.getDefaultMessage())
                    .reduce((a, b) -> a + " , " + b)
                    .orElse("Errore di validazione");
            model.addAttribute("msg", msg);
            return "error";
        }
        pro.updateProject(p, dipendentiId);
        return "redirect:/viewProgetti";
    }

    @GetMapping("/dipendentiProgetto")
    public String gestioneDipendentiProgetto(@RequestParam int id, Model model) {
        Project progetto = pro.findById(id);
        model.addAttribute("p", progetto);
        model.addAttribute("dipendenti", service.selectAll());
        return "dipendentiProgetto";
    }

    @PostMapping("/salvaDipendentiProgetto")
    public String salvaDipendentiProgetto(@RequestParam int id, @RequestParam(required = false) List<Integer> dipendentiId) {
        Project p = pro.findById(id);
        pro.updateProject(p, dipendentiId);
        return "redirect:/viewProgetti";
    }

    //_______________________________________________________________________________________________
    @PostConstruct
    public void insertPermission() {
        if (ps.count() == 0) {
            Permission guest = new Permission();
            guest.setType(PermissionType.GUEST);
            ps.save(guest);
            Permission admin = new Permission();
            admin.setType(PermissionType.ADMIN);
            ps.save(admin);
            System.out.println("Permessi inseriti");
        }
    }

}
