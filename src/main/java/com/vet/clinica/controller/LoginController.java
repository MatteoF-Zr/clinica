package com.vet.clinica.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.vet.clinica.entity.Veterinario;
import com.vet.clinica.service.VeterinarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private VeterinarioService service;

    @GetMapping({"/login", "/"})
    public String loginPage(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", error);
        }
        return "login";
    }

    @PostMapping("/login")
    public String loginProcess(@RequestParam String login, @RequestParam String senha, HttpSession session, Model model) {
        Veterinario v = service.autenticar(login, senha);
        if (v != null) {
            session.setAttribute("veterinarioLogado", v);
            return "redirect:/principal";
        }
        model.addAttribute("error", "Login ou senha inválidos");
        return "login";
    }

    @GetMapping("/principal")
    public String principal(HttpSession session, Model model) {
        Veterinario veterinario = (Veterinario) session.getAttribute("veterinarioLogado");
        if (veterinario == null) {
            return "redirect:/login";
        }
        model.addAttribute("veterinario", veterinario);
        return "principal";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
