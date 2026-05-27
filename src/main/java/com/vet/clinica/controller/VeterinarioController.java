package com.vet.clinica.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vet.clinica.entity.Veterinario;
import com.vet.clinica.service.VeterinarioService;

// Define rota principal
@RestController
@RequestMapping("/veterinarios")
public class VeterinarioController {

    @Autowired
    private VeterinarioService service;

    // Salvar veterinário
    @PostMapping
    public Veterinario salvar(@RequestBody Veterinario veterinario) {
        return service.salvar(veterinario);
    }

    // Listar todos
    @GetMapping
    public List<Veterinario> listarTodos() {
        return service.listarTodos();
    }

    // Buscar por ID
    @GetMapping("/{id}")
    public Veterinario buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // Deletar
    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }
}