# Maratona de Programação da SBC — Final 2002 (ACM-ICPC South America)

Soluções comentadas dos 8 problemas da final de 2002 (classificatório para as
finais mundiais do ICPC). Para cada problema há: o raciocínio, o algoritmo de
melhor desempenho escolhido, os pontos principais da implementação em Java e uma
ou mais abordagens alternativas.

> **Onde está o código?** Cada solução está em `src/ProblemX_Nome.java`. O foco,
> conforme pedido, são os **métodos que recebem a entrada, executam o algoritmo e
> devolvem a saída**. A leitura/escrita (parsing do formato oficial) fica isolada
> ao final de cada arquivo, apenas para permitir validar contra os casos de teste.
>
> **Validação.** Todas as soluções foram conferidas contra os dados oficiais da
> prova (entradas e saídas publicadas em `maratona.ime.usp.br/hist/2002`). Os
> exemplos do enunciado e casos novos estão em `tests/` e podem ser rodados com
> `bash tests/run_tests.sh`.

Tabela-resumo das complexidades (N, M, L, K conforme cada enunciado):

| Prob. | Tema | Algoritmo | Tempo | Espaço |
|------|------|-----------|-------|--------|
| A | Cubo mágico | Simulação geométrica 3D | O(R) por teste | O(1) |
| B | Frases verdadeiras/falsas | Union-Find com paridade | O(N·α(N)) | O(N) |
| C | Indiana Jones | Caminho minimax (Prim denso) | O(N²) | O(N) |
| D | Duty Free Shop | Soma de subconjunto (DP) | O(N·M) | O(M) |
| E | Not Too Convex Hull | Partição circular + DP | O(K³ + K·B·K²) | O(K²) |
| F | SPAM | BFS de alcance + classificação | O(msgs·(N+E)) | O(N+E) |
| G | Noise Effect | Comparação nas 8 simetrias | O(L²) | O(L²) |
| H | Supermarket | DP de subsequência | O(N + N·M) | O(M) |

---

## Problema A — Grandpa's Rubik Cube

**Resumo.** Dada uma configuração do cubo e uma lista de rotações, dizer se ao
final o cubo fica resolvido (cada face com uma única cor).

**Raciocínio.** O problema **não** pede o menor número de movimentos: a lista de
rotações é dada. Logo basta **simular** as rotações e checar as faces. O desafio
real é acertar a geometria das rotações sem errar nenhum dos 20 adesivos que cada
giro move (8 da própria face + 3×4 das faces vizinhas).

**Solução implementada (melhor desempenho).** Cada giro é O(1) (mexe um número
fixo de adesivos), então o custo total é O(R) no número de rotações — ótimo.

Para eliminar a fonte clássica de erros (escrever à mão os ciclos de permutação),
modelamos o cubo **geometricamente**:

- cada um dos 54 adesivos tem uma **posição 3D** `(x, y, z) ∈ {-1,0,1}³` e a
  **normal externa** da face em que está (método `positionOf` e `faceNormal`);
- um giro da face `f` é uma **rotação de 90° em torno da normal externa** de `f`,
  aplicada a todos os adesivos da fatia cujo coordenada no eixo da normal é igual
  à da face (`applyRotation`);
- tanto a **posição** quanto a **normal** do adesivo giram juntas; a rotação de
  90° é feita pela fórmula de Rodrigues reduzida (`rotate`): a componente paralela
  à normal é preservada e some-se `±(n × v)` conforme horário/anti-horário;
- uma tabela reversa `(posição, normal) → adesivo` (`LOCATION_BY_KEY`) descobre,
  em O(1), para onde cada adesivo vai.

Assim os ciclos de cada giro são **deduzidos automaticamente**. Verifiquei que o
modelo é um cubo válido (4 giros iguais = identidade; giro seguido do inverso =
identidade; um giro mantém exatamente 2 faces monocromáticas).

A numeração das faces (Figura 3b) foi confirmada pelos dados oficiais: a faixa
central, da esquerda para a direita, são as faces **1, 2, 3, 4** (Esquerda,
Frente, Direita, Trás); a face **5** é a de cima e a **6** a de baixo; rotação
positiva é horária (vista de fora).

**Abordagem alternativa (mesma complexidade).** Escrever, para cada uma das 6
faces, os arrays de permutação dos 20 índices afetados (e o inverso para o giro
anti-horário). É também O(R) por teste e roda igualmente rápido, mas é muito mais
propenso a erros de digitação; por isso preferi o modelo geométrico, que é
auto-verificável.

---

## Problema B — This Sentence is False

**Resumo.** N frases; a frase `i` afirma "Sentence X is true/false". Uma frase é
verdadeira sse o que ela afirma é verdadeiro. Dizer se o conjunto é **consistente**
e, em caso afirmativo, o **número máximo** de frases que podem ser verdadeiras.

**Raciocínio.** Seja `v[i]` o valor-verdade da frase `i`. As regras viram
relações de **igualdade/diferença**:

- "X is true"  ⇒ `v[i] = v[X]`      (paridade 0: `v[i] XOR v[X] = 0`);
- "X is false" ⇒ `v[i] = ¬v[X]`     (paridade 1: `v[i] XOR v[X] = 1`).

É um sistema de restrições XOR entre variáveis booleanas — exatamente o caso de
um **Union-Find com paridade** (DSU ponderado).

**Solução implementada (melhor desempenho).**

- `ParityDsu` mantém, para cada nó, a paridade (XOR) até a raiz. Ao unir `i` e
  `X` com a paridade exigida, se já estiverem no mesmo conjunto verificamos se a
  paridade existente bate; senão, há **contradição** ⇒ `Inconsistent` (trata
  inclusive auto-referências como "Sentence i is false").
- Consistente: cada componente conexa pode ser 2-colorida de duas formas (raiz
  verdadeira ou falsa). Em `countMaximumTrue`, contamos por componente quantos
  nós têm paridade 0 e quantos têm paridade 1; somamos o **máximo** dos dois (a
  cor que torna mais frases verdadeiras).

Complexidade praticamente linear, **O(N·α(N))** — ótimo para N ≤ 1000.

**Abordagem alternativa (mesma complexidade assintótica).** Modelar como grafo e
fazer **BFS/DFS de 2-coloração** por componente, detectando conflito de cor. Tem
a mesma O(N+E) e é igualmente aceitável; o DSU foi escolhido por ser mais conciso
e por lidar bem com restrições chegando em qualquer ordem.

---

## Problema C — Will Indiana Jones Get There?

**Resumo.** Muros são segmentos no plano. Indiana anda sobre eles e, para pular
de um muro a outro, usa uma tábua de comprimento ≥ distância entre os muros. Ele
carrega **uma** tábua: queremos o **menor comprimento** que permite ir do muro
inicial ao muro do refém.

**Raciocínio.** O comprimento necessário num caminho é o **maior salto** desse
caminho. Queremos minimizar esse máximo: é o clássico **caminho minimax**
(gargalo) num grafo onde cada muro é um vértice e o peso da aresta entre dois
muros é a **menor distância entre os dois segmentos** (0 se eles se tocam).

**Solução implementada (melhor desempenho).**

- `segmentDistance` calcula a distância segmento-segmento em O(1): 0 se há
  interseção (`segmentsIntersect` por orientações), senão o mínimo das quatro
  distâncias ponto-segmento (`pointToSegment`).
- `minimumBoardLength` roda um **Prim/Dijkstra denso** em que o custo de chegar a
  um vértice é o **maior peso** da melhor rota até ele: a cada passo fixa o
  vértice não resolvido de menor gargalo (`pickClosestUnsettled`) e relaxa os
  demais com `candidato = max(gargalo[atual], salto)` (`relaxNeighbours`).

Como o grafo é completo (N ≤ 1000), o Prim denso O(N²) com distâncias calculadas
sob demanda é o melhor custo-benefício: **O(N²)** tempo, **O(N)** espaço.

**Abordagens alternativas.**
- **MST + caminho:** o gargalo entre dois nós é o maior peso no caminho da
  *árvore geradora mínima*. Construir a MST (Prim O(N²)) e achar o máximo no
  caminho entre origem e destino dá o mesmo resultado.
- **Busca binária no comprimento + união:** binária no valor `d`; para cada `d`,
  une muros a distância ≤ `d` (DSU) e testa se origem e destino ficam conectados.
  Custo O(N² log(maxDist)) — também aceitável, porém um fator log mais lento.

---

## Problema D — Duty Free Shop

**Resumo.** M chocolates de uma marca e L de outra; N caixas de capacidades
fixas. Cada caixa deve ficar **cheia** com **uma só** marca (sobras descartadas).
Distribuir, ou dizer que é impossível.

**Raciocínio.** Toda caixa precisa ir para um dos dois grupos. Se o grupo da
marca Mindt soma `s`, o da Lilka soma `total − s`. As condições `s ≤ M` e
`total − s ≤ L` viram um intervalo:

```
max(0, total − L) ≤ s ≤ M
```

Logo basta saber se existe um **subconjunto de caixas com soma `s`** nesse
intervalo — o clássico **subset-sum**.

**Solução implementada (melhor desempenho).**

- `fillSubsetSums`: DP booleana 0/1 (`reachable[s]`) varrendo as somas de cima
  para baixo (uso único de cada caixa); `chosenBox[s]` guarda a caixa que fechou
  a soma `s` pela primeira vez, para reconstrução.
- `firstReachableInRange` acha a menor soma viável no intervalo; `reconstructBoxes`
  refaz o caminho e devolve os índices das caixas Mindt em ordem crescente.

Custo **O(N·M)** tempo e **O(M)** espaço (M ≤ 1000) — ótimo para esse limite.

**Abordagem alternativa (mesma complexidade, mais rápida na prática).** Usar um
**bitset** (`java.util.BitSet` ou `long[]`) para as somas alcançáveis: cada caixa
é um deslocamento + OR, processando M bits em blocos de 64. Mesmo O(N·M) teórico,
mas ~64× mais veloz na constante. Para reconstruir, guarda-se um bitset por caixa
ou refaz-se a DP.

---

## Problema E — Not Too Convex Hull

**Resumo.** Um prego "origem" e N−1 outros. Usar B elásticos formando B polígonos
convexos que cobrem todos os pregos, só se tocam na origem, têm ≥ 3 vértices, e
minimizam a **área total**.

**Raciocínio (observação-chave).** O enunciado garante que a origem **não
pertence** ao fecho convexo dos demais pregos — ou seja, ela fica no **interior**
dele. Assim os pregos **circundam** a origem por todo o giro de 360°. Como cada
elástico precisa tocar a origem e os polígonos só podem se tocar nela, cada
elástico envolve um conjunto **angularmente contíguo** de pregos (um "leque" a
partir da origem); leques vizinhos ficam separados pelo vazio angular entre eles.

Portanto:

1. ordenar os pregos pelo **ângulo polar** em torno da origem (`sortByAngleAroundOrigin`);
2. particionar esse **ciclo** em B arcos contíguos, cada um com ≥ 2 pregos (para,
   com a origem, formar um polígono de ≥ 3 vértices);
3. o custo de um arco é a **área do fecho convexo** de `{origem} ∪ arco`.

**Solução implementada (melhor desempenho).**

- Como a partição é **circular**, duplicamos a sequência (arrays `doubled*`) para
  tratar arcos que cruzam o "fim do círculo".
- `precomputeArcAreas` calcula a área do fecho convexo de cada arco (monotone
  chain em `convexHull` + shoelace em `polygonArea`), tudo com coordenadas
  **inteiras** (sem erro de ponto flutuante até a área).
- `solveCircularPartition` fixa cada possível **início do primeiro arco** e roda
  uma DP linear (`partitionFromStart`): `dp[b][t]` = menor área usando `b` arcos
  para os primeiros `t` pregos, com cada arco ≥ 2 pregos.

Custo: áreas em O(K³); DP circular em O(K·B·K²). Com K = N−1 ≤ 100 e B ≤ 50, roda
em poucos centésimos de segundo.

**Abordagem alternativa.** Em vez de testar todos os K inícios, **fixar o arco
que contém o prego 0** (enumerando seu começo e fim no ciclo) e resolver os
demais B−1 arcos por DP linear no resto. Reduz o fator extra de K, mantendo a
complexidade da DP; útil se K fosse maior.

---

## Problema F — I hate SPAM, but some people love it

**Resumo.** Pessoas e suas listas de amigos; várias mensagens de SPAM. Ao receber
uma mensagem, a pessoa a encaminha a **todos** os amigos (nunca duas vezes). Para
cada pessoa, listar os atributos adquiridos (um por SPAM).

**Raciocínio.** Toda pessoa adquire um atributo para **cada** SPAM; o que muda é
o número `T` de mensagens que ela encaminhou daquele SPAM:

- se ela é **alcançada** a partir do originador `P` (recebe a mensagem), repassa a
  todos os amigos ⇒ `T = grau de saída`;
- se **nunca** recebe, nada encaminha ⇒ `T = 0`.

O atributo vem da faixa: `T < T1` ⇒ A1; `T1 ≤ T < T2` ⇒ A2; senão A3.

**Solução implementada (melhor desempenho).** Para cada SPAM, `reachableFrom`
faz uma **BFS** no grafo direcionado de amizades a partir de `P`; depois, para
cada pessoa, calcula `T` (`reached ? grau : 0`) e classifica (`classify`). Custo
**O(msgs·(N+E))** — trivial para N ≤ 20 e ≤ 100 mensagens.

> *Sutileza* que descobri validando contra os dados oficiais: mesmo quem **não**
> recebe a mensagem ganha um atributo (com `T = 0`). É o detalhe que diferencia a
> solução correta de uma ingênua que só atribui aos alcançados.

**Abordagem alternativa.** Como N ≤ 20, dá para pré-computar o **fecho transitivo**
(alcance entre todos os pares) com Floyd-Warshall booleano O(N³) ou bitsets, e
então responder cada SPAM em O(N). Mesma ordem de grandeza, sem ganho real aqui.

---

## Problema G — Noise Effect

**Resumo.** Comparar a imagem padrão L×L de um token quadrado com a imagem lida
pelo scanner. O "grau de confiança" é a porcentagem de pixels que diferem em ≤ 100
da imagem padrão; como o token pode ser inserido de várias formas, queremos o
**maior** grau de confiança entre as orientações possíveis.

**Raciocínio.** Um quadrado tem **8 simetrias** (grupo diedral D4): 4 rotações e
as 4 rotações da imagem espelhada. Testamos todas e ficamos com a melhor.

**Solução implementada (melhor desempenho).** `bestConfidence` gera a imagem lida
e sua espelhada (`mirror`) e, para cada uma, as 4 rotações (`rotateClockwise`),
contando os pixels compatíveis (`countMatches`). Custo **O(L²)** por orientação,
ou seja **O(L²)** total (constante 8) — ótimo, pois é preciso ler L² pixels de
qualquer forma.

> Validando contra os dados oficiais ficou claro que **as reflexões são
> necessárias**: testar só as 4 rotações erra alguns casos (o token pode ser
> virado de cabeça para baixo).

**Abordagem alternativa.** Em vez de materializar cada imagem rotacionada,
mapear o índice do pixel sob a orientação dentro do laço de comparação (índices
calculados, sem alocar matrizes). Mesma O(L²) e menos memória; preferi a versão
com matrizes explícitas por ficar mais legível.

---

## Problema H — Supermarket

**Resumo.** Lista de compras `X1..XM` (em ordem) e N produtos na ordem do
corredor, cada um com identificador e preço. Comprando os itens na ordem da lista
e sem voltar no corredor, achar o **menor custo** (ou "Impossible").

**Raciocínio.** Procuramos índices crescentes no corredor cujos identificadores
casem, em ordem, com a lista, minimizando a soma dos preços — uma **subsequência**
de custo mínimo. Resolve-se com uma **DP de uma dimensão** varrida na ordem do
corredor.

**Solução implementada (melhor desempenho).**

- `best[j]` = menor custo para já ter comprado, em ordem, os `j` primeiros itens.
- Pré-indexamos as posições de cada identificador na lista (`indexShoppingListPositions`).
- Ao processar cada produto do corredor, atualizamos `best[j]` para as posições
  `j` em que esse identificador aparece, **em ordem decrescente de `j`**
  (`relaxPositionsForProduct`) — isso garante que o mesmo produto físico não seja
  usado para dois itens consecutivos no mesmo passo.

Custo **O(N + N·M)** no pior caso (cada produto casa com até M posições), mas
tipicamente O(N + N) pois M ≤ 100 e cada produto casa com poucas posições; espaço
**O(M)**. Preços são lidos em **centavos (inteiros)** para evitar erros de ponto
flutuante.

**Abordagem alternativa (mesma complexidade).** DP 2D `dp[i][j]` = menor custo
considerando os `i` primeiros produtos e `j` itens comprados, com transição
"compra ou não compra o produto `i`". É O(N·M) em tempo e espaço; a versão 1D
acima é a mesma ideia comprimida, com O(M) de memória — melhor para N = 100.000.

---

## Como rodar

```bash
cd maratona-sbc-2002
bash tests/run_tests.sh        # compila tudo e roda os casos de tests/
```

Para rodar um problema isolado com uma entrada no formato oficial:

```bash
javac -d out src/ProblemH_Supermarket.java
java -cp out ProblemH_Supermarket < tests/market_sample.in
```
