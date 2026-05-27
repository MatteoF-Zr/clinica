package com.vet.clinica.service;

import com.vet.clinica.entity.Consulta;
import com.vet.clinica.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository repository;

    // Salvar consulta
    public Consulta salvar(Consulta consulta) {
        return repository.save(consulta);
    }

    // Listar consultas
    public List<Consulta> listarTodos() {
        return repository.findAll();
    }

    // Buscar por ID
    public Consulta buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Deletar consulta
    public void deletar(Long id) {
        repository.deleteById(id);
    }
}