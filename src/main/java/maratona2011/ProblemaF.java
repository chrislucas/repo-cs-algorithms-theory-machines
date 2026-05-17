package maratona2011;

import java.util.Arrays;

/**
 * Problema F - Foco (Maratona SBC 2011)
 *
 * Dados N intervalos [A_i, B_i] (planos de foco em que cada objeto
 * fica nitido), determinar o menor numero de "pontos" (planos de foco
 * escolhidos) que estejam em pelo menos um ponto de cada intervalo.
 *
 * Algoritmo classico (cobertura por pontos): ordenar intervalos pelo
 * extremo direito; varrer mantendo o ultimo ponto escolhido (lastPick).
 *   - Para cada intervalo, se A_i > lastPick, escolher B_i como novo
 *     ponto e incrementar o contador.
 *
 * Complexidade: O(N log N) tempo, O(N) espaco. Para N=10^6, sort em
 * O(N log N) eh adequado; em Java, eh recomendado evitar Integer[] e
 * usar arrays primitivos. Aqui ordenamos um indices[] junto.
 *
 * Alternativa de mesma complexidade: ordenar (B,A) lexicograficamente
 * usando radix sort para O(N) (B <= 10^9 cabe em ints, mas exige
 * implementacao custom). Geralmente nao vale a pena na maratona.
 */
public final class ProblemaF {

    private ProblemaF() {}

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

    /**
     * Versao otimizada com arrays primitivos (para entrada de 10^6).
     * Recebe um array nx2 (a,b) e o ordena in-place por b.
     */
    public static int minimoFotosPrim(int[][] intervalos) {
        int n = intervalos.length;
        if (n == 0) return 0;
        Arrays.sort(intervalos, (x, y) -> Integer.compare(x[1], y[1]));
        int count = 0;
        long lastPick = Long.MIN_VALUE;
        for (int k = 0; k < n; k++) {
            if (intervalos[k][0] > lastPick) {
                lastPick = intervalos[k][1];
                count++;
            }
        }
        return count;
    }
}
