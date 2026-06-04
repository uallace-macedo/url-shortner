# ZipLink: Especificacao Tecnica

Este documento detalha as regras de negocio, contratos de dados e fluxos dinamicos do ecossistema ZipLink.

---

## 🎯 Problema & Escopo

### Problema
Links longos sao ruins para compartilhar em redes sociais e dificeis de rastrear. O sistema precisa gerar links curtos e seguros que redirecionem o usuario instantaneamente.

### O que o sistema FAZ (Escopo)
* Encurta uma URL valida enviada pelo usuario.
* Redireciona o usuario ao acessar o link curto.
* Expira o link automaticamente apos 30 dias.

### O que o sistema NAO FAZ (Fora do Escopo)
* Nao havera customizacao do codigo do link pelo usuario (o codigo sera gerado de forma aleatoria pelo sistema).

---

## 📋 Software Requirements Specification

<details>
<summary><b>Business Rules</b></summary>

| Requisito | Descricao                                                                                     | Status |
|-----------|-----------------------------------------------------------------------------------------------|--------|
| BR-001    | Nao e permitido o encurtamento de URLs vindas do proprio dominio do ZipLink                   | Draft  |
| BR-002    | Um mesmo usuario nao pode gerar mais de 100 links por hora                                    | Draft  |
| BR-003    | O contador de cliques deve ser incrementado de forma atomica para evitar condicoes de corrida | Draft  |
|
</details>

<details>
<summary><b>Functional Requirements</b></summary>

| Requisito | Descricao                                                                                     | Status |
|-----------|-----------------------------------------------------------------------------------------------|--------|
| FR-001    | O usuario deve conseguir criar uma conta e fazer login                                        | Draft  |
| FR-002    | O sistema deve gerar um codigo unico de 6 caracteres para cada URL encurtada                 | Draft  |
| FR-003    | O sistema deve contabilizar cada clique que a URL encurtada receber                           | Draft  |
|
</details>

<details>
<summary><b>Non-Functional Requirements</b></summary>

| Requisito | Descricao                                                                                     | Status |
|-----------|-----------------------------------------------------------------------------------------------|--------|
| NF-001    | O Core deve ser desenvolvido em Java 21 com Spring Boot 3 & Gradle                            | Draft  |
| NF-002    | O tempo de resposta para redirecionamento nao deve passar de 50ms (utilizar cache em memoria) | Draft  |
| NF-003    | Identificadores internos expostos na API devem utilizar o formato UUIDv7                      | Draft  |
|
</details>

## 🗄️ Modelagem de Dados

<details>
<summary><b>Diagrama Entidade-Relacionamento (DER)</b></summary>

```mermaid
    erDiagram
    %% Um USUARIO pode ter muitas POSTAGENS
    
    USERS ||--o{ URLS  : cria
    URLS ||--o{ CLICKS : gera
    
    USERS {
        uuid id PK
        string name "Not Null"
        string email UK "Unique Key"
        string password "Not Null"
        enum role "Not Null: USER"
    }

    URLS {
        uuid id PK
        string identifier "unique:user_id"
        string url "Not Null"
        string slug UK "Not Null"
        int click_count "0"
        int max_click_count
        date created_at "now()"
        date last_clicked_at "now()"
        uuid user_id FK
    }

    CLICKS {
        int id PK
        uuid url_id FK "Not Null"
        string referrer
        string country
        date created_at "now()"
    }
```

</details>

---

## 🔄 Fluxos Principais (Diagramas de Sequencia)

<details>
<summary><b>Fluxo 01: Encurtamento de URL (POST /v1/urls)</b></summary>

```mermaid
sequenceDiagram
    autonumber
    Client->>+API (Core): POST /v1/urls { "url": "https://..." }
    API (Core)->>+Auth: Valida Token no Header
    Auth-->>-API (Core): Token Valido (User ID)
    API (Core)->>API (Core): Gera codigo aleatorio de 6 caracteres
    API (Core)->>+Database: Salva registro no banco
    Database-->>-API (Core): Sucesso ao salvar
    API (Core)-->>-Client: 201 Created { "slug": "a8f2g1" }
```
</details>

<details>
<summary><b>Fluxo 02: Redirecionamento de URL (GET /{slug})</b></summary>

```mermaid
sequenceDiagram
    autonumber

    Client->>+Gateway: GET /{slug}
    Gateway->>+Cache: GET {slug}
    Cache-->>-Gateway: Retorna url / null

    alt Se URL existir no Cache
        Gateway-->>-Client: 302 Found (Redireciona)
    else Se URL nao existir no Cache
        activate Gateway
        Gateway->>+Database: GET {slug}
        Database-->>-Gateway: Retorna url / null
        Gateway->>+Cache: Salva url & slug (Cache-Aside)
        Cache-->>-Gateway: OK
        Gateway-->>-Client: 302 Found (Redireciona) / 404 Not Found
    end
```
</details>

---

## 🧠 Decisões Arquiteturais (ADRs)

As justificativas técnicas e os trade-offs das escolhas de design deste projeto podem ser consultados abaixo:
* [ADR 0001: Escolha do Banco de Dados e Camada de Cache](docs/adr/0001-database-choice.md)

---

## ⚙️ Como Executar (Preenchido apos o codigo existir)

Instrucões rapidas para o futuro eu (ou outro dev) rodar o projeto.

```bash
# Clonar o repositorio
git clone https://github.com/uallace-macedo/ziplink.git

# Rodar as migracões e levantar o ambiente
docker-compose up -d
```
