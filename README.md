# Maratona SBC 2011 — Soluções Otimizadas

Análise e implementação (em Java) das 9 questões da **Maratona de
Programação da SBC 2011** (Sub-Regional Brasil do ACM ICPC,
17 de Setembro de 2011), com foco no melhor desempenho assintótico
possível dentro dos limites do problema.

## Estrutura

```
src/main/java/maratona2011/    # uma classe ProblemaX.java por questão
src/test/java/maratona2011/    # test runner sem dependência externa
docs/                          # análise completa em Markdown
```

## Como executar

```bash
javac -d out src/main/java/maratona2011/*.java src/test/java/maratona2011/*.java
java -cp out maratona2011.AllTests
```

Saída esperada: **64 testes, todos passando**.

## Documentação

A análise detalhada de cada problema (raciocínio, algoritmo, código
e abordagens alternativas) está em
[`docs/maratona_sbc_2011_analise.md`](docs/maratona_sbc_2011_analise.md).

Resumo das soluções escolhidas:

| Problema | Tema | Complexidade |
| -------- | ---- | ------------ |
| A — Ácido Ribonucléico Alienígena | DP de intervalos (dobras válidas)             | O(n²)       |
| B — Botas perdidas                | Contagem por tamanho                          | O(N)        |
| C — Campeonato de SMS             | DP sobre posições dos dois polegares          | O(M · 144)  |
| D — Desvio de rua                 | SCC + pontes em multigrafo da condensação     | O(N + M)    |
| E — Estacionamento                | Simulação com `TreeMap` ordenado por posição  | O(N · K)    |
| F — Foco                          | Cobertura por pontos (greedy)                 | O(N log N)  |
| G — Guarda Costeira               | Fórmula fechada (comparação inteira)          | O(1)        |
| H — Homem, Elefante e Rato        | Segment tree com lazy de shift cíclico mod 3  | O((N+M) log N) |
| I — Incidente em Atlântida        | Visibility graph + Dijkstra com teletransportes | O((C+M)·V² + V²·M) |
