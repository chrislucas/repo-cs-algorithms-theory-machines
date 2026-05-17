package maratona2011;

/**
 * Problema C - Campeonato de SMS (Maratona SBC 2011)
 *
 * Digitacao de mensagem em teclado celular usando dois polegares
 * (um polegar sempre fixo, somente o outro pode mover ou pressionar).
 *
 * Layout do teclado (col, lin):
 *   1=(0,0) 2=(1,0) 3=(2,0)
 *   4=(0,1) 5=(1,1) 6=(2,1)
 *   7=(0,2) 8=(1,2) 9=(2,2)
 *   *=(0,3) 0=(1,3) #=(2,3)
 *
 * Velocidade do polegar = 30 cm/s. Tempo de pressao = 0.2 s.
 * Posicoes iniciais: esquerdo = tecla 4, direito = tecla 6.
 *
 * Para cada letra precisamos de N pressoes (posicao da letra na tecla).
 * Se a tecla coincide com a do char anterior, eh preciso pressionar '#'
 * antes (separador).
 *
 * Algoritmo: DP O(M * 12 * 12) onde M = tamanho da mensagem (<=140).
 *   dp[i][L][R] = tempo minimo para ter digitado os i primeiros chars
 *   com polegar esquerdo em L e direito em R.
 *
 * Transicoes para o (i+1)-esimo char (tecla K, N pressoes):
 *  - Sem #: usar polegar L (-> novo estado (K,R)) ou R (-> (L,K)).
 *  - Com #: 4 sub-casos (escolhendo qual polegar pressiona '#' e qual
 *    pressiona K). As pressoes da mesma letra ocorrem com o mesmo
 *    polegar (sem mover entre elas) - isso eh sempre otimo.
 *
 * Complexidade: O(M * 12 * 12 * 6) ~= 120k operacoes; instantaneo.
 */
public final class ProblemaC {

    // Indices de teclas (linha-major):
    public static final int KEY1 = 0, KEY2 = 1, KEY3 = 2;
    public static final int KEY4 = 3, KEY5 = 4, KEY6 = 5;
    public static final int KEY7 = 6, KEY8 = 7, KEY9 = 8;
    public static final int KEYSTAR = 9, KEY0 = 10, KEYHASH = 11;

    private static final double VEL = 30.0; // cm/s
    private static final double PRESS = 0.2; // s

    /** Distancia entre teclas em cm (=cm, lado 1). */
    public static double dist(int a, int b) {
        int dx = (a % 3) - (b % 3);
        int dy = (a / 3) - (b / 3);
        return Math.sqrt(dx * dx + dy * dy);
    }

    /** Numero de pressoes para um caractere. */
    public static int pressesFor(char c) {
        if (c == ' ') return 1;
        if (c >= 'p' && c <= 's') return c - 'p' + 1; // p,q,r,s
        if (c >= 't' && c <= 'v') return c - 't' + 1;
        if (c >= 'w' && c <= 'z') return c - 'w' + 1;
        // Restantes: 3 letras por tecla
        int pos = (c - 'a') % 3;
        // Ajustes para letras antes de 'p' (teclas 2..6, 3 letras cada).
        if (c >= 'a' && c <= 'o') {
            // letras 'a'..'o' = 15 letras, 5 teclas (2..6), 3 letras cada
            return (c - 'a') % 3 + 1;
        }
        // (qualquer caso nao previsto)
        return pos + 1;
    }

    /** Tecla a que o caractere pertence (indice 0..11). */
    public static int keyOf(char c) {
        if (c == ' ') return KEY0;
        if (c >= 'a' && c <= 'c') return KEY2;
        if (c >= 'd' && c <= 'f') return KEY3;
        if (c >= 'g' && c <= 'i') return KEY4;
        if (c >= 'j' && c <= 'l') return KEY5;
        if (c >= 'm' && c <= 'o') return KEY6;
        if (c >= 'p' && c <= 's') return KEY7;
        if (c >= 't' && c <= 'v') return KEY8;
        if (c >= 'w' && c <= 'z') return KEY9;
        throw new IllegalArgumentException("char invalido: " + c);
    }

    /**
     * Calcula o tempo minimo (em segundos) para digitar a mensagem.
     */
    public static double tempoMinimo(String msg) {
        int m = msg.length();
        if (m == 0) return 0.0;

        final int K = 12; // teclas
        final double INF = Double.POSITIVE_INFINITY;

        double[][] dp = new double[K][K];
        double[][] nxt = new double[K][K];
        for (double[] row : dp) java.util.Arrays.fill(row, INF);
        dp[KEY4][KEY6] = 0.0; // posicoes iniciais

        int prevKey = -1; // tecla do caractere anterior

        for (int i = 0; i < m; i++) {
            char c = msg.charAt(i);
            int key = keyOf(c);
            int n = pressesFor(c);
            boolean needHash = (prevKey == key);
            double pressTime = PRESS * n;

            for (double[] row : nxt) java.util.Arrays.fill(row, INF);

            for (int L = 0; L < K; L++) {
                for (int R = 0; R < K; R++) {
                    double base = dp[L][R];
                    if (base == INF) continue;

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
                        // (c) R pressiona #, L pressiona K
                        t = base
                                + dist(R, KEYHASH) / VEL + PRESS
                                + dist(L, key) / VEL + pressTime;
                        if (t < nxt[key][KEYHASH]) nxt[key][KEYHASH] = t;
                        // (d) R pressiona #, R pressiona K
                        t = base
                                + dist(R, KEYHASH) / VEL + PRESS
                                + dist(KEYHASH, key) / VEL + pressTime;
                        if (t < nxt[L][key]) nxt[L][key] = t;
                    }
                }
            }

            // swap dp e nxt
            double[][] tmp = dp;
            dp = nxt;
            nxt = tmp;
            prevKey = key;
        }

        double best = INF;
        for (int L = 0; L < K; L++)
            for (int R = 0; R < K; R++)
                if (dp[L][R] < best) best = dp[L][R];
        return best;
    }
}
