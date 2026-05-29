# Final SBC 2002 (qualificatório ICPC) — soluções otimizadas em Java

Este material acompanha a implementação em:

- `src/main/java/sbc2002/Sbc2002FinalAlgorithms.java`
- `src/test/java/sbc2002/Sbc2002FinalAlgorithmsTest.java`

Os métodos foram escritos **sem I/O**, apenas com lógica de algoritmo, como solicitado.

---

## Problema A — Grandpa’s Rubik Cube

### Ideia
Simulação direta do cubo 3x3x3:

1. Representar as 6 faces (3x3 cada).
2. Para cada rotação:
   - rotacionar a face alvo;
   - ciclar as 4 bordas adjacentes afetadas.
3. No fim, verificar se cada face está uniforme.

### Método implementado
```java
public static boolean grandpaRubikWins(String[] netRows, int[] rotations)
```

### Partes principais da implementação
- Parse da rede em 9 linhas para faces `1..6`.
- Tabelas fixas `ROTATE_NEIGHBOR` e `ROTATE_EDGE` descrevendo adjacências.
- Leitura/escrita de bordas orientadas (`readOrientedEdge`, `writeOrientedEdge`) para preservar orientação correta.
- Rotação anti-horária feita como 3 rotações horárias (simples e robusto).

### Complexidade
- Cada rotação mexe em número constante de células: **O(1)**.
- Total: **O(R)**, onde `R` = número de rotações.

### Abordagens alternativas
- Modelar por 54 stickers lineares e usar permutações pré-computadas por movimento.
- Modelar por cubies (quinas/arestas) em vez de stickers.

---

## Problema B — This Sentence is False

### Ideia
Cada sentença gera equação XOR:

- `Si = Sj` se diz “Sentence j is true”
- `Si = !Sj` se diz “Sentence j is false”

Ou seja: `Si xor Sj = p` (`p` = 0 ou 1).

Isso vira grafo de paridade por componentes conexas.

### Método implementado
```java
public static SentenceAnalysis analyzeSentences(int[] referredSentenceIndex, boolean[] saysTrue)
```

### Partes principais da implementação
- Grafo não direcionado com arestas de paridade.
- BFS por componente propagando valor relativo à raiz.
- Contradição detectada quando uma variável recebe duas paridades diferentes.
- Componente consistente: escolher atribuição da raiz (0 ou 1) que maximize número de verdadeiras.

### Complexidade
- **O(N)** tempo e **O(N)** memória.

### Abordagens alternativas
- 2-SAT com SCC (também resolve consistência, e pode ser estendido para otimização).
- DSU com paridade.

---

## Problema C — Will Indiana Jones Get There?

### Ideia
Cada segmento de parede é um nó.
Distância entre dois nós = menor distância entre os segmentos.
Com tábua de tamanho `L`, há aresta se distância `<= L`.

Queremos o menor `L` que conecta parede inicial (nó 0) à final (nó 1):
isso é o problema de **caminho minimax** (minimizar a maior aresta do caminho).

### Método implementado
```java
public static double minimumBoardLength(List<WallSegment> walls)
```

### Partes principais da implementação
- Pré-cálculo `dist[i][j]` entre segmentos (inclui interseção = 0).
- Dijkstra minimax:
  - `best[v]` = menor “maior aresta” para alcançar `v`.
  - relaxamento: `candidate = max(best[u], dist[u][v])`.

### Complexidade
- Distâncias: **O(N²)**.
- Minimax Dijkstra (matriz): **O(N²)**.
- Total: **O(N²)**.

### Abordagens alternativas
- Busca binária em `L` + BFS/DFS de conectividade, também com pré-cálculo de distâncias.
- MST + bottleneck query entre 0 e 1 (mais trabalhosa para este tamanho).

---

## Problema D — Duty Free Shop

### Ideia
Escolher quais caixas vão para Mindt com soma `S` tal que:

- `S <= M`
- `totalCapacities - S <= L`

Logo, `S` deve estar em `[total - L, M]`.

É um subset sum com reconstrução.

### Método implementado
```java
public static int[] chooseMindtBoxes(int mindt, int lilka, int[] capacities)
```

### Partes principais da implementação
- DP 1D de subset sum até `M`.
- Vetores de predecessor (`prevSum`, `prevBox`) para reconstruir a solução.
- Seleção de qualquer soma viável no intervalo requerido.

### Complexidade
- **O(N * M)** tempo, **O(M)** memória.

### Abordagens alternativas
- Bitset DP (mais rápido em constante).
- Meet-in-the-middle (não necessário para esses limites).

---

## Problema E — Not Too Convex Hull

### Ideia
Ordenar pontos por ângulo em torno da origem.
Cada elástico corresponde a um bloco angular contíguo.
Problema vira partição circular em `B` blocos minimizando soma de áreas.

### Método implementado
```java
public static double minimumWrappingArea(int bands, IntPoint[] pointsWithOrigin)
```

### Partes principais da implementação
1. Ordenação polar dos pontos (exceto origem).
2. Duplicação do vetor para tratar circularidade.
3. Pré-cálculo `area[i][j]`: área do invólucro convexo de `{origem + pontos i..j}`.
4. DP de partição linear:
   - `dp[pos][k]` = menor área para particionar sufixo em `k` blocos.
5. Rodar DP para cada possível início circular e pegar mínimo.

### Complexidade
- Pré-cálculo de áreas: aceitável para `N<=101`.
- DP: ~**O(N² * B)** (com pequeno fator adicional no pré-cálculo).

### Abordagens alternativas
- Pré-cálculo de área otimizado com hull incremental.
- DP com otimizações estruturais (mais difícil de implementar corretamente sob pressão de maratona).

---

## Problema F — I hate SPAM, but some people love it

### Ideia
Para cada SPAM:

1. Encontrar quem recebe a mensagem (alcance no grafo dirigido a partir do originador).
2. Quem recebeu encaminha uma vez para todos os amigos.
3. `T` da pessoa é:
   - `outDegree` se alcançada;
   - `0` caso contrário.
4. Aplicar limiares `(T1, T2)` para determinar atributo.

### Método implementado
```java
public static List<String> spamAttributes(int[][] friends, List<SpamMessage> messages, String[] names)
```

### Partes principais da implementação
- DFS iterativo por mensagem.
- Acúmulo de atributos por pessoa na ordem de entrada dos SPAMs.
- Geração final no formato `"Nome: attr1 attr2 ..."` .

### Complexidade
- Por mensagem: **O(N + E)**.
- Total: **O(S * (N + E))**, com `N<=20` (muito tranquilo).

### Abordagens alternativas
- BFS em vez de DFS.
- Fecho transitivo (Floyd/bitset), útil se houvesse muitas consultas com o mesmo grafo.

---

## Problema G — Noise Effect

### Ideia
Comparar imagem padrão com todas as simetrias quadradas da imagem escaneada:

- 4 rotações;
- para cada rotação, também o espelhamento horizontal.

Total de 8 transformações (grupo diedral D4).

### Método implementado
```java
public static double maximumConfidence(int[][] standard, int[][] scanned)
```

### Partes principais da implementação
- `rotate90Clockwise`
- `mirrorHorizontally`
- `countClosePixels` com condição `abs(a-b) <= 100`.
- Escolha do máximo percentual.

### Complexidade
- **O(8 * L²) = O(L²)**, memória **O(L²)** para matrizes auxiliares.

### Abordagens alternativas
- Gerar coordenadas transformadas “on-the-fly” sem criar nova matriz.
- Considerar apenas 4 rotações se o enunciado restringisse orientação sem inversão.

---

## Problema H — Supermarket

### Ideia
DP de subsequência com custo mínimo:

- Lista de compras deve ser seguida em ordem.
- Produtos no mercado só podem ser usados da esquerda para direita.

### Método implementado
```java
public static long minimumShoppingCostCents(int[] shoppingList, int[] marketProductIds, long[] marketPricesCents)
```

### Partes principais da implementação
- `prevPrefixMin[j]` = menor custo para comprar os itens anteriores usando apenas posições `<= j`.
- Para cada item da lista:
  - tentar casar com cada posição `j`;
  - manter mínimo prefixo.
- Uso de centavos (inteiro) para evitar erro de ponto flutuante.

### Complexidade
- **O(M * N)** tempo, **O(N)** memória.

### Abordagens alternativas
- Índices invertidos por produto + estrutura de mínimo prefixo (útil se os limites fossem maiores).
- DP completa `M x N` (simples, mas usa mais memória).

---

## Cobertura de testes

A suíte (`Sbc2002FinalAlgorithmsTest`) inclui:

1. **Todos os exemplos oficiais** dos problemas A, B, C, E, F, G e H.
2. **Casos extras válidos** para todos os problemas (incluindo bordas e consistência lógica).

Execução:

```bash
javac -d out $(rg --files "*.java")
java -cp out sbc2002.Sbc2002FinalAlgorithmsTest
```

Saída esperada:
```text
Todos os testes passaram.
```

