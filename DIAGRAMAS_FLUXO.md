# 🔄 Diagrama de Fluxo - Sistema de Animais

## 1. Fluxo de Acesso à Página

```
┌─────────────────┐
│  Usuário Acessa │
│   /animais      │
└────────┬────────┘
         │
         ▼
    ┌──────────────────────────┐
    │ Controller Verifica      │
    │ Sessão (logado?)         │
    └──┬──────────────────────┬┘
       │ SIM                  │ NÃO
       ▼                      ▼
  ┌────────────┐         ┌──────────────┐
  │ Service    │         │ Redireciona  │
  │ busca dados│         │ para /login  │
  └────┬───────┘         └──────────────┘
       │
       ▼
  ┌──────────────────┐
  │ Model.addAttribute│ (passa dados)
  └────┬─────────────┘
       │
       ▼
  ┌───────────────────────┐
  │ Thymeleaf renderiza   │
  │ animais.html          │
  └───────────────────────┘
```

---

## 2. Fluxo de Busca

```
┌─────────────────────────────┐
│ Usuário digita "luna"       │
│ e clica "Buscar"            │
└────────────┬────────────────┘
             │
             ▼
    ┌──────────────────────┐
    │ GET /animais?busca=  │
    │ luna                 │
    └──────┬───────────────┘
           │
           ▼
    ┌──────────────────────┐
    │ @RequestParam busca  │
    │ = "luna"             │
    └──────┬───────────────┘
           │
           ▼
    ┌──────────────────────────────┐
    │ Service.buscarPorNome("luna")│
    └──────┬───────────────────────┘
           │
           ▼
    ┌──────────────────────────────────────┐
    │ Repository.findByNomeContaining      │
    │ IgnoreCase("luna")                   │
    │ SELECT * FROM animal WHERE           │
    │ LOWER(nome) LIKE '%luna%'            │
    └──────┬───────────────────────────────┘
           │
           ▼
    ┌──────────────────────┐
    │ Retorna lista com    │
    │ animais que contêm   │
    │ "luna"               │
    └──────┬───────────────┘
           │
           ▼
    ┌──────────────────────┐
    │ Tabela atualiza      │
    │ mostrando resultados │
    └──────────────────────┘

┌─────────────────────────────┐
│ Usuário clica "Limpar"      │
│ GET /animais (sem ?busca=)  │
└────────────┬────────────────┘
             │
             ▼
    ┌──────────────────────┐
    │ Service.listarTodos()│
    └──────┬───────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ Tabela volta mostrando   │
    │ todos os animais         │
    └──────────────────────────┘
```

---

## 3. Fluxo de Cadastro

```
┌──────────────────────────────┐
│ Usuário Preenche Formulário  │
│ - Nome                       │
│ - Espécie                    │
│ - Raça                       │
│ - Dono                       │
│ - Telefone Dono              │
└─────────┬────────────────────┘
          │
          ▼
  ┌──────────────────────┐
  │ Clica "Salvar Animal"│
  └─────────┬────────────┘
            │
            ▼
    ┌──────────────────────────┐
    │ POST /animais            │
    │ (com dados do formulário)│
    └──────┬───────────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ Spring cria objeto Animal│
    │ com valores do formulário│
    └──────┬───────────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ Service.salvar(animal)   │
    └──────┬───────────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ Repository.save(animal)  │
    │ INSERT INTO animal ...   │
    └──────┬───────────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ Novo ID gerado no banco  │
    └──────┬───────────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ return "redirect:        │
    │ /animais"                │
    └──────┬───────────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ Browser vai para GET     │
    │ /animais                 │
    └──────┬───────────────────┘
           │
           ▼
    ┌──────────────────────────┐
    │ Lista recarrega com      │
    │ novo animal incluído ✅  │
    └──────────────────────────┘
```

---

## 4. Fluxo de Proteção por Sessão

```
┌──────────────────────────────┐
│ Usuário Faz Login            │
└─────────┬────────────────────┘
          │
          ▼
    ┌──────────────────────────────┐
    │ LoginController recebe        │
    │ login + senha do formulário   │
    └──────┬───────────────────────┘
           │
           ▼
    ┌──────────────────────────────┐
    │ Service.autenticar(login,    │
    │ senha) busca no banco        │
    └──────┬───────────────────────┘
           │
         ┌─┴──┬─────────────┐
         │    │             │
         ▼ SIM│             ▼ NÃO
    ┌────────┐│    ┌─────────────────┐
    │Encontrou││    │ error =         │
    └────┬───┘│    │ "Login inválido"│
         │   │    └─────────────────┘
         │   │
         └─┬─┘
           │
           ▼
    ┌────────────────────────────────┐
    │ session.setAttribute(           │
    │   "veterinarioLogado", v)       │
    └────┬─────────────────────────────┘
         │
         ▼
    ┌────────────────────────────────┐
    │ return "redirect:/principal"    │
    └────────────────────────────────┘

DEPOIS (em qualquer rota protegida como /animais):

    ┌────────────────────────────────┐
    │ Controller recebe requisição    │
    └────────┬───────────────────────┘
             │
             ▼
    ┌────────────────────────────────────────┐
    │ if (session.getAttribute(               │
    │     "veterinarioLogado") == null)       │
    └──┬──────────────────────────────────┬──┘
       │ SIM (não logado)                │ NÃO (logado)
       ▼                                 ▼
    ┌──────────────────┐         ┌─────────────────┐
    │ redirect:/login  │         │ Mostra dados    │
    └──────────────────┘         │ protegidos ✅   │
                                 └─────────────────┘
```

---

## 5. Componentes do Sistema

```
┌─────────────────────────────────────────────────┐
│              FRONTEND (HTML/Browser)              │
├─────────────────────────────────────────────────┤
│                                                  │
│  ┌────────────────┐  ┌──────────────────────┐  │
│  │ Busca Animal   │  │ Tabela de Animais    │  │
│  │ ┌─────────────┐│  │ ┌──────────────────┐ │  │
│  │ │input: busca ││  │ │Nome | Espécie ...│ │  │
│  │ │Botão Buscar ││  │ │Luna│  Gato   ...│ │  │
│  │ │Botão Limpar ││  │ │Spike│ Cachorro..│ │  │
│  │ └─────────────┘│  │ └──────────────────┘ │  │
│  └────────────────┘  └──────────────────────┘  │
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │ Formulário Novo Animal                     │ │
│  │ Nome: __________  Espécie: _________      │ │
│  │ Raça: __________  Dono: _____________    │ │
│  │ Tel: _______________                      │ │
│  │ [Salvar]  [Limpar]  [Voltar]              │ │
│  └────────────────────────────────────────────┘ │
│                                                  │
└─────────────────────────────────────────────────┘
                       │ HTTP
                       │ GET /animais?busca=...
                       │ POST /animais
                       ▼
┌─────────────────────────────────────────────────┐
│         BACKEND (Spring Boot Controller)          │
├─────────────────────────────────────────────────┤
│                                                  │
│  AnimalController                               │
│  ├─ GET /animais → listarAnimais()             │
│  │  ├─ Verifica sessão                        │
│  │  ├─ Recebe @RequestParam busca             │
│  │  └─ Retorna animais.html com dados         │
│  │                                             │
│  └─ POST /animais → salvarAnimal()            │
│     ├─ Verifica sessão                        │
│     ├─ Recebe Animal do formulário            │
│     └─ Redireciona para GET /animais          │
│                                                  │
└────────────────┬────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────┐
│         BUSINESS LOGIC (Service Layer)           │
├─────────────────────────────────────────────────┤
│                                                  │
│  AnimalService                                  │
│  ├─ salvar(animal) → repository.save()         │
│  ├─ listarTodos() → repository.findAll()       │
│  ├─ buscarPorNome(nome) → repository.find...() │
│  └─ buscarPorId(id) → repository.findById()    │
│                                                  │
└────────────────┬────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────┐
│         DATA ACCESS (Repository)                 │
├─────────────────────────────────────────────────┤
│                                                  │
│  AnimalRepository extends JpaRepository         │
│  ├─ Operações padrão (CRUD)                    │
│  └─ findByNomeContainingIgnoreCase(nome)      │
│                                                  │
└────────────────┬────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────┐
│         BANCO DE DADOS (MySQL/H2)               │
├─────────────────────────────────────────────────┤
│                                                  │
│  animal                                         │
│  ┌──┬─────┬─────────┬──────┬──────┬──────────┐ │
│  │id│nome │especie  │raca  │dono  │telefone  │ │
│  ├──┼─────┼─────────┼──────┼──────┼──────────┤ │
│  │1 │Luna │Gato     │Siamês│Maria │11988... │ │
│  │2 │Spike│Cachorro │Bulldo│João  │11999... │ │
│  │..│...  │...      │...   │...   │...      │ │
│  └──┴─────┴─────────┴──────┴──────┴──────────┘ │
│                                                  │
└─────────────────────────────────────────────────┘
```

---

## 6. Resumo das Operações HTTP

```
┌─────────────────────────────────────────────────────────┐
│ GET /animais                                            │
├─────────────────────────────────────────────────────────┤
│ Sem parâmetros: Lista todos os animais                 │
│ Com ?busca=luna: Filtra por nome contendo "luna"       │
│ Com sessão inválida: Redireciona para /login           │
│                                                         │
│ Resposta: Página HTML (animais.html)                  │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│ POST /animais                                           │
├─────────────────────────────────────────────────────────┤
│ Corpo: nome, especie, raca, dono, telefoneDono         │
│ Ação: Insere novo animal no banco                      │
│ Com sessão inválida: Redireciona para /login           │
│                                                         │
│ Resposta: Redireciona para GET /animais (lista)       │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│ GET /login                                              │
├─────────────────────────────────────────────────────────┤
│ Mostra página de login                                  │
│                                                         │
│ Resposta: Página HTML (login.html)                     │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│ POST /login                                             │
├─────────────────────────────────────────────────────────┤
│ Corpo: login, senha                                     │
│ Ação: Valida credenciais, cria sessão                  │
│                                                         │
│ Se sucesso: Redireciona para /principal                │
│ Se erro: Mostra mensagem de erro na página            │
└─────────────────────────────────────────────────────────┘
```
