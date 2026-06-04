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

Aqui você pode ver a API funcionando na prática (criando o slug e redirecionando):

<!-- ![GIF de demonstração ou Print do Postman](https://link-para-o-seu-gif.gif) -->

---

## 📐 Engenharia & Arquitetura do Sistema

Este projeto desenhado seguindo alumas praticas de engenharia de software. Toda a especificação tecnica pode ser consultada nos links abaixo:

* [📄 Especificacao Tecnica](docs/technical-spec.md): Contem o Escopo, Requisitos Funcionais, Modelagem do Banco (DER) e os Diagramas de Sequencia das principais rotas.
* [🧠 Decisoes Arquiteturais (ADRs)](docs/adr/0001-database-choice.md): Historico e justificativas dos trade-offs das tecnologias escolhidas.

---

## 🛠️ Tecnologias Utilizadas

* Java 21 / Spring Boot 3 (Gradle)
* Golang 1.26.2
* Angular 18
* PostgreSQL & Redis
* Docker & Docker Compose

---

## ⚙️ Como Executar o Projeto

```bash
# 1. Clone o repositorio
git clone https://github.com/uallace-macedo/ziplink.git

# 2. Inicialize a aplicacao
cd app
docker-compose up -d
```