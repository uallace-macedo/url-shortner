# ZipLink 🚀

<p align="left">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
  <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Go-00ADD8?style=for-the-badge&logo=go&logoColor=white" alt="Golang" />
  <img src="https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white" alt="Angular" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker" />
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL" />
  <img src="https://img.shields.io/badge/Redis-DC382D?style=for-the-badge&logo=redis&logoColor=white" alt="Redis" />
</p>

> Sistema fullstack para encurtamento de URLs com métricas de cliques e expiração automática de links.

---

## 🖥️ Demonstração & Preview

Confira abaixo o funcionamento da aplicação na prática, cobrindo os principais fluxos do sistema:

### 1. Autenticação, Encurtamento e Relatórios
Demonstração do fluxo completo de login, criação de um novo link curto, redirecionamento e consulta ao dashboard de métricas.
![Fluxo Principal de Encurtamento e Métricas](assets/short.gif)

### 2. Bloqueio por Limite de Acessos
Demonstração do sistema de segurança bloqueando o redirecionamento após o link atingir o limite máximo de cliques configurado.
![Bloqueio de Link Excedido](assets/block.gif)

### 3. Atualização de Limite em Tempo Real
Demonstração da edição do link para expandir o limite de acessos, liberando o redirecionamento instantaneamente.
![Atualização de Limite de Cliques](assets/update.gif)

---

## 📐 Engenharia & Arquitetura do Sistema

Este projeto foi desenhado seguindo boas práticas de engenharia de software. Toda a especificação técnica pode ser consultada nos links abaixo:

* [📄 Especificação Técnica](docs/technical-spec.md): Contém o Escopo, Requisitos Funcionais, Modelagem do Banco (DER) e os Diagramas de Sequência das principais rotas.
* [🧠 Decisões Arquiteturais (ADRs)](docs/adr/0001-database-choice.md): Histórico e justificativas dos trade-offs das tecnologias escolhidas.

---

## 🛠️ Tecnologias Utilizadas

* **Backend (Core & Auth):** Java 21 / Spring Boot 3 (Gradle)
* **Backend (High Performance Redirect):** Golang 1.26.2
* **Frontend:** Angular 18
* **Bancos de Dados:** PostgreSQL & Redis (Cache e Rate Limit)
* **Infraestrutura:** Docker & Docker Compose

---

## ⚙️ Como Executar o Projeto

```bash
# 1. Clone o repositório
git clone https://github.com/uallace-macedo/ziplink.git

# 2. Inicialize a aplicação via Docker
cd app
docker compose up -d
```