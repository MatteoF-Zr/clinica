package com.vet.clinica.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vet.clinica.entity.Animal;
import com.vet.clinica.repository.AnimalRepository;

@Service
public class AnimalService {

    @Autowired
    private AnimalRepository repository;

    // Salvar animal
    public Animal salvar(Animal animal) {
        return repository.save(animal);
    }

    // Listar todos
    public List<Animal> listarTodos() {
        return repository.findAll();
    }

    // Buscar por id
    public Animal buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Deletar
    public void deletar(Long id) {
        repository.deleteById(id);
    }

    // Buscar por nome
    public List<Animal> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return listarTodos();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }
}