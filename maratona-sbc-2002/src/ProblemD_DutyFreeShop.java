import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Problema D - Duty Free Shop (Maratona SBC / ICPC 2002).
 *
 * <p>Pedro tem M chocolates de uma marca (Mindt) e L de outra (Lilka), e N
 * caixas com capacidades fixas. Cada caixa deve ficar <b>completamente cheia</b>
 * com uma <b>unica</b> marca; sobras podem ser descartadas. Logo, e preciso
 * particionar TODAS as caixas em dois grupos: o grupo Mindt, cuja soma de
 * capacidades nao pode passar de M, e o grupo Lilka, cuja soma nao pode passar
 * de L.
 *
 * <p>Seja {@code total} a soma de todas as capacidades. Se o grupo Mindt soma
 * {@code s}, o grupo Lilka soma {@code total - s}. As condicoes viram:
 * <pre>   s &le; M   e   total - s &le; L   =&gt;   total - L &le; s &le; M</pre>
 * Basta entao decidir se existe um subconjunto de caixas com soma {@code s}
 * dentro do intervalo [max(0, total - L), M]. Isso e o classico problema da
 * soma de subconjunto (subset-sum), resolvido com programacao dinamica
 * booleana em O(N &middot; M), reconstruindo as caixas escolhidas.
 */
public final class ProblemD_DutyFreeShop {

    private ProblemD_DutyFreeShop() {
    }

    /**
     * Tenta distribuir os chocolates.
     *
     * @param mindt      quantidade de chocolates da marca Mindt
     * @param lilka      quantidade de chocolates da marca Lilka
     * @param capacities capacidade de cada caixa (indice 0..N-1)
     * @return lista (em ordem crescente) dos indices 1-based das caixas atribuidas
     *         a Mindt, ou {@code null} se for impossivel distribuir
     */
    public static int[] distribute(int mindt, int lilka, int[] capacities) {
        int total = 0;
        for (int capacity : capacities) {
            total += capacity;
        }

        int lowerBound = Math.max(0, total - lilka); // soma minima do grupo Mindt
        int upperBound = mindt;                       // soma maxima do grupo Mindt
        if (lowerBound > upperBound) {
            return null;
        }

        // reachable[s] indica se alguma combinacao de caixas soma exatamente s (s <= M).
        boolean[] reachable = new boolean[upperBound + 1];
        // chosenBox[s] = indice da caixa usada para alcancar s pela primeira vez.
        int[] chosenBox = new int[upperBound + 1];
        reachable[0] = true;
        Arrays.fill(chosenBox, -1);

        fillSubsetSums(capacities, reachable, chosenBox, upperBound);

        int targetSum = firstReachableInRange(reachable, lowerBound, upperBound);
        if (targetSum < 0) {
            return null;
        }
        return reconstructBoxes(targetSum, capacities, chosenBox);
    }

    /** DP 0/1 de soma de subconjunto, varrendo as somas de cima para baixo. */
    private static void fillSubsetSums(int[] capacities, boolean[] reachable,
                                       int[] chosenBox, int upperBound) {
        for (int box = 0; box < capacities.length; box++) {
            int capacity = capacities[box];
            if (capacity > upperBound) {
                continue; // caixa grande demais para o grupo Mindt; ira para Lilka.
            }
            for (int sum = upperBound; sum >= capacity; sum--) {
                if (!reachable[sum] && reachable[sum - capacity]) {
                    reachable[sum] = true;
                    chosenBox[sum] = box; // marca quem fechou esta soma (uso unico da caixa)
                }
            }
        }
    }

    private static int firstReachableInRange(boolean[] reachable, int lowerBound, int upperBound) {
        for (int sum = lowerBound; sum <= upperBound; sum++) {
            if (reachable[sum]) {
                return sum;
            }
        }
        return -1;
    }

    /** Refaz o caminho da DP para descobrir as caixas que compoem a soma alvo. */
    private static int[] reconstructBoxes(int targetSum, int[] capacities, int[] chosenBox) {
        List<Integer> boxes = new ArrayList<>();
        int sum = targetSum;
        while (sum > 0) {
            int box = chosenBox[sum];
            boxes.add(box + 1); // converte para indice 1-based exigido na saida
            sum -= capacities[box];
        }
        int[] result = new int[boxes.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = boxes.get(i);
        }
        Arrays.sort(result);
        return result;
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        FastReader in = new FastReader(System.in);
        StringBuilder out = new StringBuilder();
        while (true) {
            int mindt = in.nextInt();
            int lilka = in.nextInt();
            int n = in.nextInt();
            if (mindt == 0 && lilka == 0 && n == 0) {
                break;
            }
            int[] capacities = new int[n];
            for (int i = 0; i < n; i++) {
                capacities[i] = in.nextInt();
            }
            int[] mindtBoxes = distribute(mindt, lilka, capacities);
            if (mindtBoxes == null) {
                out.append("Impossible to distribute").append('\n');
            } else {
                out.append(mindtBoxes.length).append(' ');
                for (int box : mindtBoxes) {
                    out.append(box).append(' ');
                }
                out.append('\n');
            }
        }
        System.out.print(out);
    }

    static final class FastReader {
        private final DataInputStream stream;
        private final byte[] buffer = new byte[1 << 16];
        private int bufferPointer;
        private int bytesRead;

        FastReader(InputStream input) {
            stream = new DataInputStream(input);
        }

        int nextInt() throws IOException {
            int value = 0;
            int b = read();
            while (b == ' ' || b == '\n' || b == '\r' || b == '\t') {
                b = read();
            }
            boolean negative = b == '-';
            if (negative) {
                b = read();
            }
            while (b >= '0' && b <= '9') {
                value = value * 10 + (b - '0');
                b = read();
            }
            return negative ? -value : value;
        }

        private int read() throws IOException {
            if (bufferPointer == bytesRead) {
                bytesRead = stream.read(buffer, 0, buffer.length);
                bufferPointer = 0;
                if (bytesRead == -1) {
                    return -1;
                }
            }
            return buffer[bufferPointer++];
        }
    }
}
