import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

/**
 * Problema B - This Sentence is False (Maratona SBC / ICPC 2002).
 *
 * <p>Cada frase i tem um valor-verdade v[i]. A frase i afirma "Sentence X is
 * true/false". Como uma frase e verdadeira exatamente quando o que ela afirma e
 * verdadeiro, temos:
 * <ul>
 *   <li>"X is true"  =&gt; v[i] = v[X]      (paridade 0: v[i] XOR v[X] = 0)</li>
 *   <li>"X is false" =&gt; v[i] = NOT v[X]  (paridade 1: v[i] XOR v[X] = 1)</li>
 * </ul>
 *
 * <p>Isso e um sistema de restricoes de igualdade/diferenca entre variaveis
 * booleanas, resolvido com <b>Union-Find com paridade</b> (DSU ponderado). Se em
 * algum ciclo a paridade exigida contradiz a ja conhecida, o documento e
 * inconsistente. Caso contrario, cada componente conexa pode ser 2-colorida de
 * duas formas (raiz verdadeira ou falsa); escolhemos a que maximiza o numero de
 * frases verdadeiras.
 *
 * <p>Complexidade praticamente linear: O(N &middot; &alpha;(N)).
 */
public final class ProblemB_Sentence {

    private ProblemB_Sentence() {
    }

    /** Resultado: ou inconsistente, ou o numero maximo de frases verdadeiras. */
    public static final class Result {
        public final boolean consistent;
        public final int maxTrueSentences;

        private Result(boolean consistent, int maxTrueSentences) {
            this.consistent = consistent;
            this.maxTrueSentences = maxTrueSentences;
        }

        static Result inconsistent() {
            return new Result(false, 0);
        }

        static Result of(int maxTrue) {
            return new Result(true, maxTrue);
        }
    }

    /**
     * Resolve um documento.
     *
     * @param sentenceCount numero de frases N
     * @param referencedSentence referencedSentence[i] = X, a frase citada pela frase i (1..N)
     * @param claimsTrue claimsTrue[i] = true se a frase i afirma "X is true"
     *                   (indices 1..N usados em ambos os vetores)
     * @return resultado consistente/inconsistente e o maximo de verdadeiras
     */
    public static Result solve(int sentenceCount, int[] referencedSentence, boolean[] claimsTrue) {
        ParityDsu dsu = new ParityDsu(sentenceCount);

        for (int i = 1; i <= sentenceCount; i++) {
            int x = referencedSentence[i];
            int requiredParity = claimsTrue[i] ? 0 : 1; // v[i] XOR v[x]
            if (!dsu.union(i, x, requiredParity)) {
                return Result.inconsistent();
            }
        }
        return Result.of(countMaximumTrue(sentenceCount, dsu));
    }

    /**
     * Para cada componente, contamos quantos nos tem paridade 0 e quantos tem
     * paridade 1 em relacao a raiz. Tornar a raiz verdadeira faz "verdadeiras" as
     * frases de paridade 0; torna-la falsa faz verdadeiras as de paridade 1.
     * Somamos o melhor dos dois por componente.
     */
    private static int countMaximumTrue(int sentenceCount, ParityDsu dsu) {
        // parityCount[root][p] = numero de nos com paridade p ate a raiz.
        int[][] parityCount = new int[sentenceCount + 1][2];
        for (int i = 1; i <= sentenceCount; i++) {
            int root = dsu.find(i);
            parityCount[root][dsu.parityToRoot(i)]++;
        }

        int total = 0;
        for (int root = 1; root <= sentenceCount; root++) {
            if (dsu.find(root) == root) { // soma uma vez por componente
                total += Math.max(parityCount[root][0], parityCount[root][1]);
            }
        }
        return total;
    }

    /** Union-Find que mantem a paridade (XOR) de cada no ate a sua raiz. */
    static final class ParityDsu {
        private final int[] parent;
        private final int[] parityToParent; // 0 ou 1
        private final int[] rank;

        ParityDsu(int size) {
            parent = new int[size + 1];
            parityToParent = new int[size + 1];
            rank = new int[size + 1];
            for (int i = 0; i <= size; i++) {
                parent[i] = i;
            }
        }

        /** Raiz da componente de x (com compressao de caminho mantendo a paridade). */
        int find(int x) {
            if (parent[x] == x) {
                return x;
            }
            int root = find(parent[x]);
            parityToParent[x] ^= parityToParent[parent[x]];
            parent[x] = root;
            return root;
        }

        /** Paridade acumulada de x ate a raiz (chame apos find para compressao). */
        int parityToRoot(int x) {
            find(x);
            return parityToParent[x];
        }

        /**
         * Impoe v[a] XOR v[b] = parity. Devolve false se houver contradicao.
         */
        boolean union(int a, int b, int parity) {
            int rootA = find(a);
            int rootB = find(b);
            int parityA = parityToParent[a];
            int parityB = parityToParent[b];

            if (rootA == rootB) {
                // Ja conectados: a paridade existente precisa bater com a exigida.
                return (parityA ^ parityB) == parity;
            }

            // Anexa a arvore menor sob a maior (union by rank).
            if (rank[rootA] < rank[rootB]) {
                int tmp = rootA; rootA = rootB; rootB = tmp;
                int tmpP = parityA; parityA = parityB; parityB = tmpP;
            }
            parent[rootB] = rootA;
            // queremos parityA XOR parityB XOR parityToParent[rootB] = parity
            parityToParent[rootB] = parityA ^ parityB ^ parity;
            if (rank[rootA] == rank[rootB]) {
                rank[rootA]++;
            }
            return true;
        }
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder out = new StringBuilder();
        String line;
        while ((line = nextNonEmpty(reader)) != null) {
            int n = Integer.parseInt(line.trim());
            if (n == 0) {
                break;
            }
            int[] referenced = new int[n + 1];
            boolean[] claimsTrue = new boolean[n + 1];
            for (int i = 1; i <= n; i++) {
                parseSentence(nextNonEmpty(reader), i, referenced, claimsTrue);
            }
            Result result = solve(n, referenced, claimsTrue);
            out.append(result.consistent ? Integer.toString(result.maxTrueSentences) : "Inconsistent")
               .append('\n');
        }
        System.out.print(out);
    }

    /** Le "Sentence X is true."/"Sentence X is false." */
    private static void parseSentence(String sentence, int index, int[] referenced, boolean[] claimsTrue) {
        StringTokenizer tokenizer = new StringTokenizer(sentence);
        tokenizer.nextToken();                                  // "Sentence"
        referenced[index] = Integer.parseInt(tokenizer.nextToken());
        tokenizer.nextToken();                                  // "is"
        String truth = tokenizer.nextToken();                   // "true." ou "false."
        claimsTrue[index] = truth.startsWith("true");
    }

    private static String nextNonEmpty(BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                return line;
            }
        }
        return null;
    }
}
