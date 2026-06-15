package com.vet.clinica.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.vet.clinica.entity.Animal;
import com.vet.clinica.service.AnimalService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/animais")
public class AnimalController {

    @Autowired
    private AnimalService service;

    // Exibir página de animais com listagem
    @GetMapping
    public String listarAnimais(
            @RequestParam(value = "busca", required = false) String busca,
            HttpSession session,
            Model model) {
        
        // Verifica se usuário está logado
        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        // Busca animals com base no filtro
        List<Animal> animais;
        if (busca != null && !busca.trim().isEmpty()) {
            animais = service.buscarPorNome(busca);
            model.addAttribute("termoBusca", busca);
        } else {
            animais = service.listarTodos();
        }

        model.addAttribute("animais", animais);
        return "animais";
    }

    // Salvar novo animal
    @PostMapping
    public String salvarAnimal(
            Animal animal,
            HttpSession session) {
        
        // Verifica se usuário está logado
        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        service.salvar(animal);
        return "redirect:/animais";
    }

    // Exibir formulário de edição
    @GetMapping("/editar/{id}")
    public String editarAnimal(@PathVariable Long id,
            HttpSession session,
            Model model) {
        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        Animal animal = service.buscarPorId(id);
        if (animal == null) {
            return "redirect:/animais";
        }

        model.addAttribute("animal", animal);
        return "animal-editar";
    }

    // Salvar edição do animal
    @PostMapping("/editar")
    public String salvarEdicaoAnimal(
            Animal animal,
            HttpSession session) {
        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        service.salvar(animal);
        return "redirect:/animais";
    }

    // Excluir animal
    @PostMapping("/deletar/{id}")
    public String deletarAnimal(
            @PathVariable Long id,
            HttpSession session) {
        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        service.deletar(id);
        return "redirect:/animais";
    }
}