# Pokédex — Hudson Lima

Pokédex feita para portfólio: o **backend Spring Boot** consome a [PokéAPI](https://pokeapi.co), trata a resposta e entrega um DTO limpo para o **frontend React**, que mostra o card do Pokémon com cor por tipo e barras de stats animadas.

## Stack
- Java 17 + Spring Boot 3.3.5 (RestClient, cache em memória com ConcurrentHashMap)
- React + Vite + TypeScript

## Como rodar
Backend (porta 8080):
```bash
cd backend
mvn spring-boot:run
```
Frontend (porta 5173):
```bash
cd frontend
npm install
npm run dev
```
Busque por nome ou número, ex: `pikachu` ou `25`.

## Endpoint
`GET /api/pokemon/{nomeOuId}` — retorna id, nome, altura (m), peso (kg), tipos, stats, sprite/artwork oficial e habilidades. Pokémon inexistente retorna 404 com mensagem amigável.

Projeto de estudo de Hudson Lima (ADS — Cruzeiro do Sul Virtual, Desenvolvedor Java — SENAI).
