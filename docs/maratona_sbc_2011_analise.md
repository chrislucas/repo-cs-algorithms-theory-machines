# Maratona SBC 2011 — Análise e Soluções Otimizadas

Este documento apresenta, para cada um dos 9 problemas da prova **Maratona
SBC 2011 (Sub-Regional Brasil do ACM ICPC)**, a análise do enunciado, o
raciocínio para chegar à solução de melhor desempenho, a implementação em
Java e abordagens alternativas com complexidade equivalente ou aceitável
para o contexto da maratona.

Todas as soluções foram validadas contra os exemplos oficiais e
contra casos de teste adicionais que projetei para cobrir corner cases.
O test runner está em `src/test/java/maratona2011/AllTests.java` — basta
executar (após compilar):

```bash
javac -d out src/main/java/maratona2011/*.java src/test/java/maratona2011/*.java
java -cp out maratona2011.AllTests
```

Resultado atual: **64 / 64 testes passam**.

---

## Sumário das complexidades escolhidas

| Problema | Tema                                                | Tempo                | Espaço     |
| -------- | --------------------------------------------------- | -------------------- | ---------- |
| A        | DP de intervalos (dobras válidas)                   | O(n²)                | O(n²)      |
| B        | Contagem por chave                                  | O(N)                 | O(1)       |
| C        | DP com dois polegares                               | O(M · 12² · 6)       | O(12²)     |
| D        | SCC + pontes em multigrafo da condensação           | O(N + M)             | O(N + M)   |
| E        | Simulação com `TreeMap` de ocupados                 | O(N · K) ≤ O(N²)     | O(N)       |
| F        | Cobertura por pontos (greedy)                       | O(N log N)           | O(N)       |
| G        | Fórmula fechada                                     | O(1)                 | O(1)       |
| H        | Segment tree com lazy de shift cíclico mod 3        | O((N + M) log N)     | O(N)       |
| I        | Visibility graph + Dijkstra com estado de teleports | O(V² · M + C · V²)   | O(V²)      |

---

## Problema A — Ácido Ribonucléico Alienígena

### Raciocínio

A fita é composta pelas bases `B, C, F, S`. Só são permitidos pares
`B–S` e `C–F`. Uma **dobra** é a escolha de um intervalo `[i, j]` da
fita; quando a dobra ocorre, **todas** as bases do intervalo se ligam
com suas correspondentes simétricas:
`(i, j), (i+1, j-1), (i+2, j-2), …`.

A interpretação do enunciado fica clara olhando o exemplo `SFBC → 0`:
o par `(F, B)` no centro não é válido, então a dobra inteira não pode
ocorrer; logo dobras precisam ter **todos** os pares simétricos
válidos. Em consequência, o comprimento da dobra precisa ser par
(senão sobraria uma base no meio sem par, violando "todas se ligam").

Múltiplas dobras podem coexistir, desde que sejam **disjuntas**.
Queremos maximizar a soma das ligações sobre todas as escolhas.

### Algoritmo

Programação dinâmica em duas etapas:

1. `canFold[i][j]` = `true` se podemos dobrar `[i, j]`:
   - `len = j - i + 1` precisa ser par.
   - `isPair(s[i], s[j])` e `canFold[i+1][j-1]` (ou intervalo vazio).
2. `bonds[i][j] = (j - i + 1) / 2` se `canFold[i][j]`, caso contrário 0.
3. `dp[i]` = melhor pontuação considerando o prefixo `s[0..i-1]`:
   - `dp[i] = dp[i-1]` (não termina dobra em `i-1`)
   - `dp[i] = max(dp[i], dp[j] + bonds[j][i-1])` para todo `j` com
     `(i - j)` par.

Complexidade: **O(n²)** tempo e **O(n²)** espaço. Para `n ≤ 300`,
isso é trivial (~90 000 operações).

### Implementação (trecho-chave)

```45:54:src/main/java/maratona2011/ProblemaA.java
        boolean[][] canFold = new boolean[n][n];
        int[][] bonds = new int[n][n];
        for (int len = 2; len <= n; len += 2) { // somente comprimentos pares
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                if (!isPair(s[i], s[j])) continue;
                boolean inner = (i + 1 > j - 1) || canFold[i + 1][j - 1];
                if (inner) {
                    canFold[i][j] = true;
                    bonds[i][j] = len / 2;
                }
```

### Abordagens alternativas

- **DP "à Nussinov"** clássica para pareamento de RNA — `dp[i][j]` =
  máx. de pares em `s[i..j]` permitindo qualquer aninhamento. Custo
  O(n³). Para este problema, daria respostas erradas pois permitiria
  pares não-simétricos (ex.: `S_F_B_C` com par `(S,B)` e `(F,C)` em
  posições não simétricas). Não se aplica.
- **DP em O(n²)** com `bonds[i][j]` armazenado como inteiro
  monotônico — mesma complexidade da minha solução; só muda a forma
  de representar `canFold`. Sem ganho.

---

## Problema B — Botas perdidas

### Raciocínio

Cada bota tem um tamanho `M ∈ [30, 60]` e um lado `D` ou `E`. Para
formar um par correto precisamos de duas botas com o mesmo tamanho,
uma `D` e uma `E`. Para cada tamanho `t`, podemos formar
`min(dir[t], esq[t])` pares.

### Algoritmo

- Contadores `dir[31..60]` e `esq[31..60]`.
- Soma de `min(dir[t], esq[t])`.

**O(N)** tempo, espaço O(1).

```16:31:src/main/java/maratona2011/ProblemaB.java
    public static int contarPares(int[] tamanhos, char[] lados) {
        int n = tamanhos.length;
        int[] dir = new int[61];
        int[] esq = new int[61];
        for (int i = 0; i < n; i++) {
            int t = tamanhos[i];
            if (lados[i] == 'D') dir[t]++;
            else esq[t]++;
        }
        int total = 0;
        for (int t = 30; t <= 60; t++) {
            total += Math.min(dir[t], esq[t]);
        }
        return total;
    }
```

### Abordagens alternativas

- `HashMap<Integer, int[2]>` se a faixa de tamanhos fosse grande:
  mesma complexidade O(N).
- Ordenar e fazer two-pointer: O(N log N), pior.

---

## Problema C — Campeonato de SMS

### Raciocínio

O teclado é uma grade 4×3 onde cada célula mede 1 cm de lado. A
distância entre dois centros de tecla é simplesmente a euclidiana
entre suas coordenadas (col, lin) em cm.

Os polegares começam em `4` (esquerdo) e `6` (direito). Como um
polegar sempre segura o aparelho, apenas um polegar pode estar
realizando uma ação (movimento ou pressão) em cada instante. Logo a
linha do tempo é uma sequência de ações sequenciais.

Para digitar um caractere `c`:
- Identifica-se a tecla `K(c)` e o número de pressões `N(c)` (posição
  da letra na tecla).
- Se `K(c)` é a mesma tecla do caractere anterior, deve-se pressionar
  `#` antes (para separar as sequências).

Para a sub-sequência de `N` pressões da letra (sem `#`), o ótimo é
**sempre usar o mesmo polegar** (nada se ganha movendo entre
pressões iguais). Por outro lado, a pressão de `#` (quando ocorre)
pode ser feita por um polegar enquanto o outro fica disponível para
mover-se até a tecla da letra logo em seguida.

Modelamos com **DP de estado `dp[L][R]`** (posição dos dois
polegares), atualizando para cada caractere. Em cada transição
consideramos no máximo 6 sub-casos (2 sem `#`, 4 com `#`).

### Implementação

Transições principais para um char com tecla `K` e `N` pressões:

- Sem `#`:
  - L pressiona: `tempo += dist(L, K)/30 + 0.2·N`, novo estado `(K, R)`.
  - R pressiona: simétrico.
- Com `#`:
  - L pressiona `#` e L pressiona K → `(K, R)`.
  - L pressiona `#` e R pressiona K → `(#, K)`.
  - R pressiona `#` e L pressiona K → `(K, #)`.
  - R pressiona `#` e R pressiona K → `(L, K)`.

Cada transição custa `O(12² · 6)` = 864; com até 140 caracteres
temos `~120 000` operações.

```111:139:src/main/java/maratona2011/ProblemaC.java
                    if (!needHash) {
                        // usar polegar esquerdo
                        double t = base + dist(L, key) / VEL + pressTime;
                        if (t < nxt[key][R]) nxt[key][R] = t;
                        // usar polegar direito
                        t = base + dist(R, key) / VEL + pressTime;
                        if (t < nxt[L][key]) nxt[L][key] = t;
                    } else {
                        // 4 sub-casos com pressao previa de '#'
                        // (a) L pressiona #, L pressiona K
                        double t = base
                                + dist(L, KEYHASH) / VEL + PRESS
                                + dist(KEYHASH, key) / VEL + pressTime;
                        if (t < nxt[key][R]) nxt[key][R] = t;
                        // (b) L pressiona #, R pressiona K
                        t = base
                                + dist(L, KEYHASH) / VEL + PRESS
                                + dist(R, key) / VEL + pressTime;
                        if (t < nxt[KEYHASH][key]) nxt[KEYHASH][key] = t;
```

### Abordagens alternativas

- **BFS/Dijkstra** modelando cada pressão como um nó. Custo similar,
  mas a DP é mais simples e direta para `M ≤ 140`.
- Algoritmo guloso "use o polegar mais perto" — falha em casos onde
  manter um polegar afastado para a próxima letra é melhor.

---

## Problema D — Desvio de rua

### Raciocínio

Removemos a primeira aresta. Em seguida classificamos:

- `'-'`: o grafo orientado (com mão dupla como duas arestas) ainda é
  **fortemente conexo**.
- `'*'`: o grafo subjacente (ignorando direções) **não é conexo** —
  nenhuma modificação resolve.
- `'1'`: podemos achar uma **orientação das ruas de mão única** que
  torna tudo fortemente conexo, mantendo duplas como bidirecionais.
- `'2'`: precisamos converter alguma mão única para dupla.

A chave para distinguir `'1'` vs `'2'`:

1. Comprimimos as **SCCs** do digrafo `D`. Toda aresta dupla está
   internamente em uma SCC (pois conecta `u → v` e `v → u`).
2. Toda aresta inter-SCC na condensação corresponde a uma **rua de
   mão única**, e portanto podemos flipá-la livremente.
3. A condensação é um DAG. Queremos orientar essas arestas de modo
   que o DAG vire fortemente conexo. Pelo **Teorema de Robbins**,
   isso é possível se e somente se o **multigrafo subjacente da
   condensação for 2-aresta-conexo** (não tiver pontes). Múltiplas
   arestas paralelas contam, então usamos a versão de pontes em
   multigrafo.

### Algoritmo

1. Conectividade do subjacente: **DFS/BFS**.
2. SCCs: **Kosaraju** ou Tarjan (O(N + M)).
3. Pontes no multigrafo da condensação: **DFS clássica de pontes**,
   ignorando arestas que retornem pelo mesmo `edgeId` do pai.

Complexidade total **O(N + M)**.

### Trecho-chave (decisão final)

```62:71:src/main/java/maratona2011/ProblemaD.java
        for (int i = 1; i < m; i++) {
            int a = ruas[i][0], b = ruas[i][1];
            int ca = comp[a], cb = comp[b];
            if (ca == cb) continue; // intra-SCC
            // multigrafo nao-direcionado, dois lados, com mesmo id de aresta
            condAdj[ca].add(new int[]{cb, edgeId});
            condAdj[cb].add(new int[]{ca, edgeId});
            edgeId++;
        }

        boolean temPonte = hasBridge(nComp, condAdj);
        return temPonte ? '2' : '1';
```

### Abordagens alternativas

- **Programação por max-flow** para orientação de grafos mistos:
  funciona, mas é mais complicada e desnecessária aqui.
- **Tarjan iterativo** em vez de Kosaraju — mesma complexidade.

---

## Problema E — Estacionamento

### Raciocínio

Mantém-se uma estrutura de **veículos ocupados** ordenada por
posição inicial. Para cada chegada, percorrem-se os veículos na
ordem, calculando o tamanho do espaço livre antes de cada um (e do
último até `C`); a primeira lacuna `≥ Q` é onde o veículo é
estacionado. Para cada saída, removemos a entrada correspondente.

### Algoritmo

`TreeMap<Integer, Integer>` mapeando `início → fim` do veículo +
`HashMap<placa, início>` para localização O(log N) na saída.

- Chegada: O(K) onde K = número de veículos estacionados (≤ N).
- Saída: O(log N).

Pior caso O(N²) ≈ 10⁸, mas na prática muito menor; passa
folgado em Java.

```33:62:src/main/java/maratona2011/ProblemaE.java
    public static int faturamento(int c, Evento[] eventos) {
        TreeMap<Integer, Integer> ocupado = new TreeMap<>(); // inicio -> fim (exclusivo)
        Map<Integer, Integer> placaInicio = new HashMap<>();
        int faturamento = 0;

        for (Evento e : eventos) {
            if (e.tipo == Tipo.CHEGADA) {
                Integer pos = encontrarVaga(c, ocupado, e.comprimento);
                if (pos != null) {
                    ocupado.put(pos, pos + e.comprimento);
                    placaInicio.put(e.placa, pos);
                    faturamento += 10;
                }
            } else {
                Integer inicio = placaInicio.remove(e.placa);
                if (inicio != null) ocupado.remove(inicio);
            }
        }
        return faturamento;
    }
```

### Abordagens alternativas

- **Lista duplamente encadeada** de blocos (livres/ocupados) +
  `HashMap` de placa → nó. Mesma complexidade, código um pouco mais
  manual.
- **Segment tree** de tamanho `C` com "máximo de gap" para achar a
  primeira posição com gap `≥ Q` em O(log C). Total
  O((N + C) log C) — overkill aqui mas é a versão estritamente
  ótima.

---

## Problema F — Foco

### Raciocínio

Cada objeto define um intervalo `[Aᵢ, Bᵢ]`. Queremos o menor
conjunto de pontos (planos de foco) tal que todo intervalo contenha
pelo menos um ponto. Esse é o clássico **interval point cover**.

O guloso ótimo é: ordenar pelo extremo direito `Bᵢ`; para cada
intervalo, se ainda não está coberto pelo último ponto escolhido,
escolher o ponto `Bᵢ`.

### Algoritmo

Ordenar por `B` em O(N log N); varrer em O(N). Para N = 10⁶, a
ordenação domina e Java consegue ~1 s usando arrays primitivos.

```24:41:src/main/java/maratona2011/ProblemaF.java
    public static int minimoFotos(int[] a, int[] b) {
        int n = a.length;
        if (n == 0) return 0;

        // Ordena pelos indices conforme b[] (extremo direito).
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (x, y) -> Integer.compare(b[x], b[y]));

        int count = 0;
        long lastPick = Long.MIN_VALUE;
        for (int k = 0; k < n; k++) {
            int i = idx[k];
            if (a[i] > lastPick) {
                lastPick = b[i];
                count++;
            }
        }
        return count;
    }
```

### Abordagens alternativas

- Ordenar com **radix sort** em O(N) (já que `B ≤ 10⁹` cabe em 32
  bits). Útil em C++; em Java raramente vale a pena.
- DP O(N²) sobre intervalos — incorreta/ineficiente.

---

## Problema G — Guarda Costeira

### Raciocínio

Modelando geometricamente: fugitivo parte de `(D, 0)` e move em `+y`
a `V_F`; guarda parte de `(0, 0)` e pode mover em qualquer direção
a `V_G`. Para interceptar no instante `t` precisamos
`sqrt(D² + V_F²·t²) ≤ V_G·t`, ou seja
`t ≥ D / sqrt(V_G² − V_F²)`. Para acontecer antes da linha das 12
milhas: `V_F · t ≤ 12`.

Combinando (com `V_G > V_F`):
`D · V_F ≤ 12 · sqrt(V_G² − V_F²)` → `D²·V_F² ≤ 144·(V_G² − V_F²)`.

Usamos inteiros (`long`) para evitar problemas de ponto flutuante.

### Implementação

```24:34:src/main/java/maratona2011/ProblemaG.java
    public static char alcanca(int d, int vf, int vg) {
        if (vg <= vf) {
            // Velocidade do guarda menor ou igual: nunca alcanca.
            // (caso vg == vf: distancia guarda-fugitivo nao diminui)
            return 'N';
        }
        long lhs = (long) d * d * (long) vf * vf;
        long rhs = 144L * ((long) vg * vg - (long) vf * vf);
        return lhs <= rhs ? 'S' : 'N';
    }
```

### Abordagens alternativas

- Solução com **double** (`Math.sqrt`): correta na prática mas
  perigosa por causa do exemplo de empate (`9 12 15`). A versão
  inteira é estritamente melhor.

---

## Problema H — Homem, Elefante e Rato

### Raciocínio

Cada jogador começa em H. Há duas operações de range:
- `M A B`: aplica `+1 mod 3` na "estratégia" de cada jogador em `[A,B]`.
- `C A B`: conta `(H, E, R)` no intervalo `[A, B]`.

A operação `M` em range com `+1 mod 3` é uma rotação cíclica dos
contadores; isto admite **lazy propagation** com chave `0, 1, 2`.

### Algoritmo: Segment Tree com Lazy

Cada nó guarda `(cntH, cntE, cntR)` e `lazy ∈ {0, 1, 2}`.

Aplicar shift `k` em um nó:
- `k=1`: `(H, E, R) → (R, H, E)` (quem era R agora é H, etc.).
- `k=2`: `(H, E, R) → (E, R, H)`.

Updates e queries em O(log N). Para N = 10⁵ e M = 10⁶ operações,
~2·10⁷ trabalho — viável.

```42:60:src/main/java/maratona2011/ProblemaH.java
    private void applyShift(int node, int k) {
        if (k == 0) return;
        if (k == 1) {
            // (H,E,R) -> (R,H,E)
            int h = cnt[0][node];
            cnt[0][node] = cnt[2][node];
            cnt[2][node] = cnt[1][node];
            cnt[1][node] = h;
        } else { // k == 2
            // (H,E,R) -> (E,R,H)
            int h = cnt[0][node];
            cnt[0][node] = cnt[1][node];
            cnt[1][node] = cnt[2][node];
            cnt[2][node] = h;
        }
        lazy[node] = (lazy[node] + k) % 3;
    }
```

### Abordagens alternativas

- **3 BITs (Fenwick) com range update + point query** acumulando
  o shift por jogador; query precisa percorrer o range. Possível
  com `(N + Q · √N)` se usarmos sqrt decomposition; pior que
  segment tree para os limites do problema.
- **Sqrt decomposition** com blocos de tamanho `√N`: mesma
  complexidade total `O((N + M)·√N)` ~ 3·10⁸ — pode ser folgado
  em C++ mas arriscado em Java.
- Segment tree é a opção clean e ótima.

---

## Problema I — Incidente em Atlântida

### Raciocínio

Dr. Quem caminha (custo = distância euclidiana, mas paredes
bloqueiam) e pode usar até `T` teletransportes entre cabines, cada
um a custo zero de distância mas exigindo **linha de visão** entre
as cabines envolvidas.

Há uma sutileza importante visível no exemplo 3 do enunciado:

- Para **caminhar**, o personagem pode passar pelos **endpoints** de
  uma parede (paredes têm espessura zero — o ínfimo da distância é
  alcançado tocando exatamente o endpoint).
- Para **linha de visão** (teletransporte), o feixe de luz é
  bloqueado se tocar **qualquer ponto da parede**, **inclusive
  endpoints**.

Por exemplo, no caso 3 com parede `(5,0)–(5,5)` e cabines em
`(1,0)` e `(9,0)`, o segmento `(1,0)–(9,0)` toca o endpoint `(5,0)`,
logo NÃO permite teletransporte; o caminho a pé direto
`(0,0)–(10,0)` toca o mesmo endpoint, mas pode ser feito caminhando.

### Algoritmo

1. **Grafo de visibilidade** com vértices: start, portal, cabines e
   os dois endpoints de cada parede. Para cada par de vértices,
   verificamos visibilidade pela regra **frouxa** (caminhada).
2. Computamos a matriz de distâncias mínimas de caminhada entre os
   nós de "alto nível" `{start, portal, cabines}` rodando
   **Dijkstra denso** O(V²) a partir de cada um.
3. Construímos um segundo grafo de alto nível com arestas de
   caminhada (peso = distância mínima caminhada) e arestas de
   teletransporte (entre cabines com linha de visão **estrita**;
   peso 0, consome 1 teletransporte).
4. **Dijkstra com estado** `(nó, teleports_usados ∈ 0..T)`: até
   `(C+2)·(T+1) ≤ 2 652` estados, trivial.

Com `M ≤ 50` paredes, `C ≤ 50` cabines, `T ≤ 50` temos:
- `V_vis ≤ 152`, visibilidade O(V² · M) ~ 1.2M.
- Dijkstra denso O(V²) repetido `(C+2)` vezes ~ 1.2M.
- Dijkstra de estado: insignificante.

Roda em poucos milissegundos.

### Trechos-chave

Visibilidade dupla:

```142:170:src/main/java/maratona2011/ProblemaI.java
    /**
     * Visibilidade para CAMINHADA: bloqueia somente se o segmento PQ
     * atravessa o INTERIOR de uma parede (corte estritamente interno).
     * Tocar em endpoint da parede ou ser endpoint do segmento e' OK.
     */
    private static boolean visibleWalk(long x1, long y1, long x2, long y2, int[][] paredes) {
        for (int[] w : paredes) {
            long x3 = w[0], y3 = w[1], x4 = w[2], y4 = w[3];
            if (crossesInterior(x1, y1, x2, y2, x3, y3, x4, y4)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Linha de visao estrita para TELETRANSPORTE: bloqueia se segmento
     * toca QUALQUER ponto da parede (interior ou endpoint).
     */
    private static boolean visibleSight(long x1, long y1, long x2, long y2, int[][] paredes) {
        for (int[] w : paredes) {
            long x3 = w[0], y3 = w[1], x4 = w[2], y4 = w[3];
            if (touchesSegment(x1, y1, x2, y2, x3, y3, x4, y4)) {
                return false;
            }
        }
        return true;
    }
```

Dijkstra com estado de teletransportes (resumido):

```81:104:src/main/java/maratona2011/ProblemaI.java
            // arestas de caminhada
            for (int v = 0; v < H; v++) {
                if (v == u) continue;
                double w = walk[u][v];
                if (Double.isInfinite(w)) continue;
                double nd = cd + w;
                int idx = v * (t + 1) + k;
                if (nd < dist[idx]) {
                    dist[idx] = nd;
                    pq.add(new double[]{nd, v, k});
                }
            }
            // arestas de teletransporte (apenas entre cabines, k < T,
            // com linha de visao estrita - sem tocar nem mesmo endpoint)
            if (k < t && u >= 2 && u < H) {
                for (int v = 2; v < H; v++) {
                    if (v == u) continue;
                    if (!visTele[u][v]) continue;
                    int idx = v * (t + 1) + (k + 1);
                    if (cd < dist[idx]) {
                        dist[idx] = cd;
                        pq.add(new double[]{cd, v, k + 1});
                    }
                }
            }
```

### Abordagens alternativas

- **A***: poderia substituir o Dijkstra de estado, mas o ganho é
  irrelevante para os limites do problema.
- **Floyd–Warshall** no grafo de visibilidade: O(V³) ~ 3.5M — também
  viável e ainda mais simples para implementar; útil se quiser
  evitar Dijkstra denso repetido.
- **Visibility graph com casca convexa**: mais complicado e
  desnecessário aqui — só vale a pena para entradas muito maiores.

---

## Casos de teste adicionais

Além dos exemplos oficiais, criei testes complementares para validar
edge cases:

- **A**: base única, par válido isolado, par inválido, palíndromo
  perfeito, string sem matches, mix de pares, intervalo ímpar.
- **B**: todas direitas, empate de tamanhos, lista vazia, tamanhos
  mínimo e máximo.
- **C**: caractere único no polegar inicial (`g` e `m`), dois
  caracteres em teclas distintas (`gm`).
- **D**: duas duplas paralelas, ciclo só de únicas, 2 nós com única
  extra.
- **E**: veículo maior que pista (não cobra), lotação perfeita.
- **F**: todos intervalos iguais, todos disjuntos, único intervalo
  grande.
- **G**: fugitivo muito mais rápido, igualdade trivial.
- **H**: 3 shifts (volta ao início), 1 jogador.
- **I**: caminho direto sem paredes, contorno sem teletransporte.

Todos os 64 testes passam.
