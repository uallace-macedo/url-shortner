# ADR 0001: Escolha do Banco de Dados para o Encurtador de URL

* **Status:** Aceito
* **Data:** 2026-05-29
* **Autor:** Uallace Macedo

---

## 1. Contexto
Precisamos escolher um mecanismo de persistencia para armazenar os mapeamentos de URL e os dados de usuarios. O sistema exige leituras extremamente rapidas para nao impactar o tempo de redirecionamento, alem de consistencia na criacao de novos links unicos.

## 2. Alternativas Consideradas

* **Opcao 1: Apenas PostgreSQL (Relacional):** Garante integridade e unicidade dos codigos gerados via chaves primarias/indices unicos. Porem, leituras em disco sob alta carga podem se tornar um gargalo para o redirecionamento.
* **Opcao 2: Abordagem Hibrida (PostgreSQL + Redis):** PostgreSQL atua como a fonte da verdade e o Redis funciona como uma camada de cache na frente para servir os redirecionamentos em memoria.

## 3. Decisao Tecnica
Foi escolhida a **Opcao 2 (Abordagem Hibrida: PostgreSQL + Redis)**.

## 4. Consequencias

### Positivas (Beneficios)
* O tempo de resposta para o usuario final que clica no link encurtado sera minimo, ja que o Redis busca a informacao direto da memoria RAM.
* Garantia de consistencia e facilidade para gerar relatorios futuros usando o modelo relacional do Postgres.

### Negativas (Trade-offs / Custos)
* Aumento da complexidade da infraestrutura local e de producao (agora precisamos gerenciar dois servicos de banco de dados e um ambiente com Docker).
* Necessidade de implementar uma estrategia de invalidacao de cache para garantir que URLs deletadas ou expiradas tambem sumam do Redis.