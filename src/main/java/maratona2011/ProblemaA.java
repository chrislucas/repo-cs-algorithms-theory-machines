package maratona2011;

/**
 * Problema A - Acido Ribonucleico Alienigena (Maratona SBC 2011)
 *
 * Dada uma fita de RNAA composta pelas bases B, C, F, S, escolher
 * uma colecao de intervalos disjuntos da fita para "dobrar"; cada
 * dobra forma ligacoes entre pares simetricos (i,j) do intervalo,
 * mas somente se (s[i],s[j]) for um par valido (B-S ou C-F).
 *
 * Maximizar o numero total de ligacoes.
 *
 * Interpretacao: "todas as bases neste intervalo se ligam com suas
 * correspondentes" -> uma dobra so eh possivel se o intervalo tem
 * comprimento par e TODOS os pares simetricos sao validos.
 * Verificado contra os exemplos do enunciado (em particular SFBC -> 0).
 *
 * Algoritmo: DP de intervalos O(n^2) tempo e espaco.
 *  - canFold[i][j] = true se podemos dobrar [i,j] (comprimento par e
 *    todos os pares simetricos validos).
 *    canFold[i][j] = isPair(s[i],s[j])
 *                    && (i+1 > j-1 || canFold[i+1][j-1])
 *    (so para len par; para len impar canFold[i][j] = false).
 *  - bonds[i][j] = canFold[i][j] ? (j-i+1)/2 : 0.
 *  - dp[i] = max ligacoes considerando o prefixo s[0..i-1].
 *    dp[i] = max( dp[i-1], max_{j<i, (i-j) par} dp[j] + bonds[j][i-1] ).
 *
 * Para n <= 300, isso eh trivialmente folgado.
 */
public final class ProblemaA {

    private ProblemaA() {}

    public static int maxLigacoes(String fita) {
        int n = fita.length();
        if (n <= 1) return 0;
        char[] s = fita.toCharArray();

        // canFold[i][j] e bonds[i][j].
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
            }
        }

        // dp[i] = melhor pontuacao usando os i primeiros caracteres.
        int[] dp = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            dp[i] = dp[i - 1]; // nao terminar dobra em i-1
            // Considerar dobrar [j..i-1]; comprimento (i-j) precisa ser par.
            for (int j = i - 2; j >= 0; j -= 2) {
                if (bonds[j][i - 1] == 0) continue;
                int cand = dp[j] + bonds[j][i - 1];
                if (cand > dp[i]) dp[i] = cand;
            }
        }
        return dp[n];
    }

    private static boolean isPair(char a, char b) {
        return (a == 'B' && b == 'S') || (a == 'S' && b == 'B')
            || (a == 'C' && b == 'F') || (a == 'F' && b == 'C');
    }
}
