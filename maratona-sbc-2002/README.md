# Maratona de Programação da SBC — Final 2002 (ACM-ICPC South America)

Soluções em Java dos 8 problemas da final de 2002, buscando sempre o algoritmo de
**melhor desempenho**. A explicação completa de cada problema (raciocínio,
implementação e abordagens alternativas) está em [`SOLUCOES.md`](SOLUCOES.md).

## Estrutura

```
maratona-sbc-2002/
├── SOLUCOES.md            # explicações detalhadas, problema a problema
├── src/                   # uma classe por problema
│   ├── ProblemA_RubikCube.java          # simulação geométrica do cubo
│   ├── ProblemB_Sentence.java           # Union-Find com paridade
│   ├── ProblemC_IndianaJones.java       # caminho minimax (gargalo)
│   ├── ProblemD_DutyFreeShop.java       # soma de subconjunto (DP)
│   ├── ProblemE_NotTooConvexHull.java   # partição circular + fecho convexo
│   ├── ProblemF_Spam.java               # BFS de alcance + classificação
│   ├── ProblemG_NoiseEffect.java        # 8 simetrias do quadrado
│   └── ProblemH_Supermarket.java        # DP de subsequência
└── tests/                 # exemplos do enunciado (*_sample) e casos novos (*_new)
    └── run_tests.sh
```

Cada classe expõe os **métodos do algoritmo** (que recebem a entrada já estruturada
e devolvem a resposta) separados da leitura/escrita, que existe apenas para
validar contra os casos de teste.

## Rodando os testes

```bash
bash tests/run_tests.sh
```

O script compila `src/*.java`, executa cada `tests/<nome>.in` e compara com
`tests/<nome>.expected`. Todas as soluções também foram conferidas contra os
dados oficiais da prova (entradas e saídas publicadas pela organização).
