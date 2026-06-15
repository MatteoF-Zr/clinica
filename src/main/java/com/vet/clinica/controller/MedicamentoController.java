package com.vet.clinica.controller;

import java.time.LocalDate;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.vet.clinica.entity.Medicamento;
import com.vet.clinica.service.MedicamentoService;

@Controller
@RequestMapping("/medicamentos")
public class MedicamentoController {

    @Autowired
    private MedicamentoService service;

    @GetMapping
    public String listarMedicamentos(HttpSession session, Model model) {
        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("medicamentos", service.listarTodosOrdenado());
        model.addAttribute("novoMedicamento", new Medicamento());
        return "medicamentos";
    }

    @PostMapping("/adicionar")
    public String adicionarMedicamento(Medicamento medicamento, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        if (medicamento.getQuantidadeAtual() == null) {
            medicamento.setQuantidadeAtual(0);
        }
        if (medicamento.getQuantidadeMinima() == null) {
            medicamento.setQuantidadeMinima(0);
        }
        service.salvar(medicamento);
        redirectAttributes.addFlashAttribute("mensagem", "Medicamento cadastrado com sucesso.");
        return "redirect:/medicamentos";
    }

    @PostMapping("/movimentacao")
    public String movimentarMedicamento(
            @RequestParam Long medicamentoId,
            @RequestParam String tipo,
            @RequestParam Integer quantidade,
            @RequestParam String data,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("veterinarioLogado") == null) {
            return "redirect:/login";
        }

        Medicamento medicamento = service.buscarPorId(medicamentoId);
        if (medicamento == null) {
            redirectAttributes.addFlashAttribute("mensagem", "Medicamento não encontrado.");
            return "redirect:/medicamentos";
        }

        LocalDate dataMovimentacao = null;
        if (data != null && !data.isBlank()) {
            try {
                dataMovimentacao = LocalDate.parse(data);
            } catch (Exception e) {
                dataMovimentacao = null;
            }
        }

        if (quantidade == null || quantidade <= 0) {
            redirectAttributes.addFlashAttribute("mensagem", "Informe uma quantidade válida.");
            return "redirect:/medicamentos";
        }

        if ("SAIDA".equalsIgnoreCase(tipo)) {
            if (quantidade > medicamento.getQuantidadeAtual()) {
                redirectAttributes.addFlashAttribute("mensagem", "Não é possível realizar saída maior que o estoque atual.");
                return "redirect:/medicamentos";
            }
            medicamento.setQuantidadeAtual(medicamento.getQuantidadeAtual() - quantidade);
            service.salvar(medicamento);
            if (medicamento.getQuantidadeAtual() < medicamento.getQuantidadeMinima()) {
                redirectAttributes.addFlashAttribute("alerta", "Saída realizada em " + formatDate(dataMovimentacao) + ". Estoque abaixo do mínimo.");
            } else {
                redirectAttributes.addFlashAttribute("mensagem", "Saída realizada em " + formatDate(dataMovimentacao) + ".");
            }
        } else {
            medicamento.setQuantidadeAtual(medicamento.getQuantidadeAtual() + quantidade);
            service.salvar(medicamento);
            redirectAttributes.addFlashAttribute("mensagem", "Entrada realizada em " + formatDate(dataMovimentacao) + ".");
        }

        return "redirect:/medicamentos";
    }

    private String formatDate(LocalDate dataMovimentacao) {
        return dataMovimentacao != null ? dataMovimentacao.toString() : "data não informada";
    }
}