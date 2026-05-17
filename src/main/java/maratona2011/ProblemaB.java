package maratona2011;

/**
 * Problema B - Botas perdidas (Maratona SBC 2011)
 *
 * Dadas N botas (cada uma com tamanho M e lado 'D' ou 'E'),
 * contar quantos pares corretos podem ser formados.
 *
 * Algoritmo trivial: contar, para cada tamanho, quantas botas
 * direitas e esquerdas existem. O total de pares eh a soma de
 * min(dir[t], esq[t]) sobre todos os tamanhos t.
 *
 * Complexidade: O(N) tempo, O(1) espaco extra (tamanhos limitados a 60).
 */
public final class ProblemaB {

    private ProblemaB() {}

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
}
