package com.vet.clinica.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Diz que essa classe é uma tabela do banco
@Entity

// Nome da tabela no MySQL
@Table(name = "veterinario")
public class Veterinario {

    // Define chave primária
    @Id

    // Auto incremento no banco
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome do veterinário
    private String nome;

    // Especialidade
    private String especialidade;

    // Registro profissional
    private String crmv;

    // Login e senha para autenticação
    private String login;

    private String senha;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public String getCrmv() {
        return crmv;
    }

    public void setCrmv(String crmv) {
        this.crmv = crmv;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}