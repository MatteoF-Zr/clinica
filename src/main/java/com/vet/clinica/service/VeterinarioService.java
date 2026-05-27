package com.vet.clinica.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vet.clinica.entity.Veterinario;
import com.vet.clinica.repository.VeterinarioRepository;

@Service
public class VeterinarioService {

    // Injeta o repository
    @Autowired
    private VeterinarioRepository repository;

    // Salvar veterinário
    public Veterinario salvar(Veterinario veterinario) {
        return repository.save(veterinario);
    }

    // Buscar todos
    public List<Veterinario> listarTodos() {
        return repository.findAll();
    }

    // Buscar por ID
    public Veterinario buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Deletar
    public void deletar(Long id) {
        repository.deleteById(id);
    }

    // Autenticar por login e senha
    public Veterinario autenticar(String login, String senha) {
        Veterinario v = repository.findByLogin(login);
        if (v != null && v.getSenha() != null && v.getSenha().equals(senha)) {
            return v;
        }
        return null;
    }
}