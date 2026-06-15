package com.vet.clinica.service;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vet.clinica.entity.Medicamento;
import com.vet.clinica.repository.MedicamentoRepository;

@Service
public class MedicamentoService {

    @Autowired
    private MedicamentoRepository repository;

    public Medicamento salvar(Medicamento medicamento) {
        if (medicamento.getQuantidadeAtual() == null) {
            medicamento.setQuantidadeAtual(0);
        }
        if (medicamento.getQuantidadeMinima() == null) {
            medicamento.setQuantidadeMinima(0);
        }
        return repository.save(medicamento);
    }

    public List<Medicamento> listarTodosOrdenado() {
        return repository.findAllByOrderByNomeAsc();
    }

    public Medicamento buscarPorId(Long id) {
        Objects.requireNonNull(id, "O id do medicamento não pode ser nulo");
        return repository.findById(id).orElse(null);
    }

    public void deletar(Long id) {
        Objects.requireNonNull(id, "O id do medicamento não pode ser nulo");
        repository.deleteById(id);
    }
}
