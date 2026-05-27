package com.vet.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vet.clinica.entity.Animal;

// Repositório do animal
@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {
    
    // Buscar animais por nome (case-insensitive e parcial)
    List<Animal> findByNomeContainingIgnoreCase(String nome);
}