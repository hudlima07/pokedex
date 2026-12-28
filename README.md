# Pokédex — Hudson Lima

Pokédex feita para portfólio: o **backend Spring Boot** consome a [PokéAPI](https://pokeapi.co), trata a resposta e entrega DTOs limpos para o **frontend React**, que mostra a grade de Pokémon com cor por tipo, detalhe com barras de stats animadas e favoritos salvos no navegador.

## Funcionalidades
- Lista paginada de Pokémon em grade de cards (20 por página)
- Filtro por tipo (fogo, água, elétrico...)
- Busca por nome ou número
- Detalhe ao clicar no card: stats, habilidades, altura e peso
- Favoritar com ♥, salvo no `localStorage`, com aba de favoritos
- Cache em memória no backend para não chamar a PokéAPI à toa
- Testes unitários do service e do controller + CI no GitHub Actions

## Stack
- Java 17 + Spring Boot 3.3.5 (RestClient, cache em memória com ConcurrentHashMap, JUnit/Mockito)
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

## Endpoints
- `GET /api/pokemon?limit=20&offset=0` — lista paginada (resumo para os cards)
- `GET /api/pokemon/tipo/{tipo}?limit=20&offset=0` — filtro por tipo, ex: `fire`
- `GET /api/pokemon/{nomeOuId}` — detalhe completo: id, nome, altura (m), peso (kg), tipos, stats, sprite/artwork oficial e habilidades. Pokémon inexistente retorna 404 com mensagem amigável.

## Testes
```bash
cd backend
mvn test
```

Projeto de estudo de Hudson Lima (ADS — Cruzeiro do Sul Virtual, Desenvolvedor Java — SENAI).
