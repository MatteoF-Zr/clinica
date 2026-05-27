package com.vet.clinica.repository;

import com.vet.clinica.entity.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Repositório da consulta
@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

}