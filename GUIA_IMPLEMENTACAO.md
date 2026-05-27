# 📚 Guia Explicativo - Sistema de Cadastro de Animais

## 🎯 Objetivo
Implementar um sistema completo de gerenciamento de animais com:
- Listagem automática
- Busca por nome
- Cadastro de novos animais
- Proteção por sessão

---

## 🏗️ Arquitetura (Padrão MVC)

### 1️⃣ **Repository (Camada de Dados)**
**Arquivo:** `AnimalRepository.java`

```java
List<Animal> findByNomeContainingIgnoreCase(String nome);
```

**O que faz?**
- Busca animais cujo nome **contém** o termo digitado
- `IgnoreCase` = ignora maiúsculas/minúsculas
- Exemplo: buscar "LUNA" encontra "luna", "Luna", "LUNA"

**Por quê?**
- Deixa a busca mais amigável e flexível
- O Spring Data JPA cria essa query automaticamente

---

### 2️⃣ **Service (Lógica de Negócio)**
**Arquivo:** `AnimalService.java`

```java
public List<Animal> buscarPorNome(String nome) {
    if (nome == null || nome.trim().isEmpty()) {
        return listarTodos();  // Se vazio, retorna todos
    }
    return repository.findByNomeContainingIgnoreCase(nome);
}
```

**O que faz?**
- Controla a lógica da busca
- Se o campo estiver vazio → lista todos os animais
- Se houver texto → busca apenas os que correspondem

**Por quê?**
- Centraliza a lógica (não repete no Controller)
- Fácil de testar e manter

---

### 3️⃣ **Controller (Rotas e Requisições)**
**Arquivo:** `AnimalController.java`

#### **Rota GET /animais** - Exibir página

```java
@GetMapping
public String listarAnimais(
        @RequestParam(value = "busca", required = false) String busca,
        HttpSession session,
        Model model) {
    
    // ✅ PROTEÇÃO: Verifica se está logado
    if (session.getAttribute("veterinarioLogado") == null) {
        return "redirect:/login";
    }

    // Busca com filtro opcional
    List<Animal> animais;
    if (busca != null && !busca.trim().isEmpty()) {
        animais = service.buscarPorNome(busca);
        model.addAttribute("termoBusca", busca);  // Mantém texto na busca
    } else {
        animais = service.listarTodos();
    }

    model.addAttribute("animais", animais);
    return "animais";  // Retorna página HTML
}
```

**Fluxo:**
1. Usuário acessa `/animais` ou `/animais?busca=luna`
2. Controller verifica se está logado
3. Se não → redireciona para `/login`
4. Se sim → busca os dados e passa para a página HTML via `Model`
5. Retorna `animais.html` preenchida com os dados

#### **Rota POST /animais** - Salvar novo animal

```java
@PostMapping
public String salvarAnimal(Animal animal, HttpSession session) {
    // ✅ Mesma proteção
    if (session.getAttribute("veterinarioLogado") == null) {
        return "redirect:/login";
    }

    service.salvar(animal);  // Salva no banco
    return "redirect:/animais";  // Volta para listagem
}
```

**Fluxo:**
1. Usuário preenche formulário e clica "Salvar"
2. Dados são enviados em POST para `/animais`
3. Controller valida sessão
4. Salva no banco via Service
5. Redireciona para `/animais` para ver o novo animal

---

### 4️⃣ **Página HTML (Thymeleaf)**
**Arquivo:** `animais.html`

#### **Parte 1: Busca**
```html
<form method="get" action="/animais" class="busca-container">
    <input 
        type="text" 
        name="busca" 
        placeholder="Digite o nome do animal..." 
        th:value="${termoBusca}"  <!-- Mantém termo digitado -->
    />
    <button type="submit">🔍 Buscar</button>
    <a href="/animais" class="limpar-btn">Limpar</a>
</form>
```

**Como funciona:**
- Campo `name="busca"` → passa como parâmetro GET
- `/animais?busca=luna` → Controller recebe "luna"
- `th:value="${termoBusca}"` → Thymeleaf preenche com o último termo (feedback)

#### **Parte 2: Tabela**
```html
<table>
    <thead>
        <tr>
            <th>Nome</th>
            <th>Espécie</th>
            <th>Raça</th>
            <th>Dono</th>
            <th>Telefone</th>
        </tr>
    </thead>
    <tbody>
        <tr th:each="animal : ${animais}">
            <td th:text="${animal.nome}">-</td>
            <td th:text="${animal.especie}">-</td>
            <td th:text="${animal.raca}">-</td>
            <td th:text="${animal.dono}">-</td>
            <td th:text="${animal.telefoneDono}">-</td>
        </tr>
    </tbody>
</table>
```

**Como funciona:**
- `th:each="animal : ${animais}"` → loop em cada animal da lista
- `th:text="${animal.nome}"` → exibe o valor do objeto
- `-` → valor padrão se estiver vazio (tratamento)

#### **Parte 3: Formulário**
```html
<form method="post" action="/animais" class="formulario-container">
    <input type="text" id="nome" name="nome" required />
    <input type="text" id="especie" name="especie" required />
    <input type="text" id="raca" name="raca" required />
    <input type="text" id="dono" name="dono" required />
    <input type="text" id="telefoneDono" name="telefoneDono" required />
    
    <button type="submit">💾 Salvar Animal</button>
</form>
```

**Como funciona:**
- `method="post"` → envia dados em POST para `/animais`
- `name="..."` → Spring converte automaticamente para campos da classe Animal
- `required` → validação HTML5 (não deixa enviar vazio)

---

## 🔄 Fluxo Completo de Execução

### Cenário 1: Usuário acessa /animais sem estar logado
```
1. Browser → GET /animais
2. Controller recebe requisição
3. Verifica: session.getAttribute("veterinarioLogado") == null? SIM
4. Controller: return "redirect:/login"
5. Browser redireciona para login ✅
```

### Cenário 2: Usuário logado abre /animais
```
1. Browser → GET /animais
2. Controller recebe requisição
3. Verifica: session.getAttribute("veterinarioLogado") == null? NÃO
4. busca == null? SIM → listarTodos()
5. Model.addAttribute("animais", [...])
6. return "animais" → Thymeleaf renderiza página
7. Tabela exibe todos os animais ✅
```

### Cenário 3: Usuário busca por "luna"
```
1. Browser → GET /animais?busca=luna
2. Controller recebe "luna" em @RequestParam
3. Service.buscarPorNome("luna")
4. Repository busca no banco: WHERE nome LIKE '%luna%'
5. Model.addAttribute("animais", [animal1, animal2])
6. Model.addAttribute("termoBusca", "luna")
7. Tabela exibe 2 resultados, campo mostra "luna" ✅
```

### Cenário 4: Usuário cadastra novo animal
```
1. Preenche: Nome=Spike, Espécie=Cachorro, Raça=Bulldog, Dono=João, Tel=11999
2. Clica "Salvar"
3. Browser → POST /animais (dados do formulário)
4. Spring cria objeto: Animal(nome="Spike", especie="Cachorro", ...)
5. Service.salvar(animal) → banco de dados
6. Controller: return "redirect:/animais"
7. Browser vai para GET /animais
8. Nova lista com Spike incluído aparece ✅
```

---

## 🛡️ Proteção por Sessão

### Como funciona:
```java
if (session.getAttribute("veterinarioLogado") == null) {
    return "redirect:/login";
}
```

**Explicação:**
- `session` = dados armazenados do usuário logado
- Quando faz login em `LoginController`:
  ```java
  session.setAttribute("veterinarioLogado", v);
  ```
  Salva o veterinário na sessão
  
- Se não estiver na sessão = não está logado = redireciona para login
- Isso protege as rotas `/animais`

---

## 🗄️ Banco de Dados

### Tabela `animal` esperada:
```sql
CREATE TABLE animal (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    especie VARCHAR(255),
    raca VARCHAR(255),
    dono VARCHAR(255),
    telefone_dono VARCHAR(255)
);
```

**Nota:** Spring Boot cria automaticamente via JPA/Hibernate se configurado

---

## 📝 Resumo das Mudanças

| Arquivo | Mudança |
|---------|---------|
| **AnimalRepository.java** | ✅ Adicionado método `findByNomeContainingIgnoreCase` |
| **AnimalService.java** | ✅ Adicionado método `buscarPorNome` com validação |
| **AnimalController.java** | ✅ Mudado de @RestController para @Controller |
| | ✅ Adicionada proteção de sessão |
| | ✅ GET /animais com filtro de busca |
| | ✅ POST /animais para salvar novo animal |
| **animais.html** | ✨ NOVO - Página com tabela, busca e formulário |
| **principal.html** | ✅ Link adicionado para /animais |

---

## ✅ Teste Passo a Passo

### 1. Compile o projeto:
```bash
mvn clean package
```

### 2. Inicie a aplicação:
```bash
java -jar target/clinica-0.0.1-SNAPSHOT.jar
```

### 3. Abra no navegador: `http://localhost:8080`

### 4. Testes:

| Teste | Ação | Esperado |
|-------|------|----------|
| Sem login | Digita `http://localhost:8080/animais` | Redireciona para login ✅ |
| Login | Digita credenciais | Vai para principal ✅ |
| Botão | Clica "Gerenciar Animais" | Abre página de animais ✅ |
| Listagem | Abre `/animais` logado | Tabela aparece com animais ✅ |
| Busca | Digita "luna" | Tabela filtra apenas "luna" ✅ |
| Limpar | Clica "Limpar" | Volta a mostrar todos ✅ |
| Cadastro | Preenche formulário | Animal aparece na tabela ✅ |
| Voltar | Clica "Voltar" | Volta para principal ✅ |

---

## 🎓 Conceitos Aprendidos

✅ **MVC** - Separação de responsabilidades  
✅ **Spring Data JPA** - Queries automáticas  
✅ **Thymeleaf** - Template engine dinâmica  
✅ **HttpSession** - Gerenciar usuário logado  
✅ **HTTP Methods** - GET (consultar), POST (enviar)  
✅ **@RequestParam** - Receber parâmetros de URL/formulário  
✅ **Model** - Passar dados para página  
✅ **Validação** - Proteger rotas com sessão  

---

## 💡 Dicas Importantes

1. **Sempre verificar sessão** antes de retornar dados sensíveis
2. **Model.addAttribute()** faz dados ficarem disponíveis no HTML via `${}`
3. **th:each** no Thymeleaf repete elementos para cada item da lista
4. **method="post"** no formulário = envia dados no corpo da requisição (mais seguro)
5. **required** em inputs faz validação antes de enviar
6. **th:value** preenche campo com valor do servidor (feedback)

Tudo pronto! Seu sistema está implementado e seguro! 🎉
