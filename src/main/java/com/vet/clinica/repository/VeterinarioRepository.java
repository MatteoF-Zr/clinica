package com.vet.clinica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vet.clinica.entity.Veterinario;

// Diz que é um repositório
@Repository
public interface VeterinarioRepository extends JpaRepository<Veterinario, Long> {
	// Buscar por login para autenticação
	Veterinario findByLogin(String login);
}