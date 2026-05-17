package maratona2011;

import java.util.ArrayList;
import java.util.List;

/**
 * Problema H - Homem, Elefante e Rato (Maratona SBC 2011)
 *
 * N jogadores em fila, todos comecam jogando Homem (estado 0).
 * Operacoes:
 *   M A B : aplicar shift +1 em todos os jogadores em [A,B]
 *           (H -> E -> R -> H)
 *   C A B : contar quantos H, E, R existem em [A,B]
 *
 * Algoritmo: Segment tree iterativa/recursiva com lazy propagation.
 *   Cada no armazena (cntH, cntE, cntR) e um lazy = shift acumulado
 *   (0,1,2) ainda nao propagado aos filhos.
 *
 *   Aplicar shift k em um no:
 *     k=1 -> (H,E,R) torna-se (R,H,E)
 *     k=2 -> (H,E,R) torna-se (E,R,H)
 *
 * Complexidade: O((N + M) log N) tempo. Para N=1e5 e M=1e6: ~2e7
 * operacoes, viavel em Java.
 *
 * Abordagem alternativa de mesma complexidade: tres BITs (Fenwick)
 * com "interval update / point query" e reconstruir o estado de cada
 * jogador na consulta -- mas exige mais cuidado e nao eh mais simples.
 */
public final class ProblemaH {

    private final int n;
    private final int[][] cnt; // cnt[0]=H, cnt[1]=E, cnt[2]=R
    private final int[] lazy;
    private final int size;

    public ProblemaH(int n) {
        this.n = n;
        int s = 1;
        while (s < Math.max(1, n)) s <<= 1;
        this.size = s;
        this.cnt = new int[3][2 * s];
        this.lazy = new int[2 * s];
        build(1, 0, size - 1);
    }

    private void build(int node, int l, int r) {
        if (l >= n) {
            cnt[0][node] = 0;
            cnt[1][node] = 0;
            cnt[2][node] = 0;
            return;
        }
        if (l == r) {
            cnt[0][node] = 1; // Homem inicialmente
            cnt[1][node] = 0;
            cnt[2][node] = 0;
            return;
        }
        int mid = (l + r) >>> 1;
        build(node << 1, l, mid);
        build((node << 1) | 1, mid + 1, r);
        for (int k = 0; k < 3; k++)
            cnt[k][node] = cnt[k][node << 1] + cnt[k][(node << 1) | 1];
    }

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

    private void push(int node) {
        if (lazy[node] != 0) {
            applyShift(node << 1, lazy[node]);
            applyShift((node << 1) | 1, lazy[node]);
            lazy[node] = 0;
        }
    }

    public void mudar(int a, int b) { // 1-indexed [a,b]
        update(1, 0, size - 1, a - 1, b - 1);
    }

    private void update(int node, int l, int r, int ql, int qr) {
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) {
            applyShift(node, 1);
            return;
        }
        push(node);
        int mid = (l + r) >>> 1;
        update(node << 1, l, mid, ql, qr);
        update((node << 1) | 1, mid + 1, r, ql, qr);
        for (int k = 0; k < 3; k++)
            cnt[k][node] = cnt[k][node << 1] + cnt[k][(node << 1) | 1];
    }

    /** Retorna {cntH, cntE, cntR} no intervalo [a,b] (1-indexed). */
    public int[] contar(int a, int b) {
        int[] out = new int[3];
        query(1, 0, size - 1, a - 1, b - 1, out);
        return out;
    }

    private void query(int node, int l, int r, int ql, int qr, int[] out) {
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) {
            for (int k = 0; k < 3; k++) out[k] += cnt[k][node];
            return;
        }
        push(node);
        int mid = (l + r) >>> 1;
        query(node << 1, l, mid, ql, qr, out);
        query((node << 1) | 1, mid + 1, r, ql, qr, out);
    }

    /**
     * Conveniencia: processar um caso de teste inteiro.
     * @param n numero de jogadores
     * @param ops cada op = {tipo, a, b} com tipo=0 para 'M' e tipo=1 para 'C'.
     * @return lista de respostas para cada 'C', cada uma {H,E,R}.
     */
    public static List<int[]> processar(int n, int[][] ops) {
        ProblemaH st = new ProblemaH(n);
        List<int[]> resp = new ArrayList<>();
        for (int[] op : ops) {
            if (op[0] == 0) st.mudar(op[1], op[2]);
            else resp.add(st.contar(op[1], op[2]));
        }
        return resp;
    }
}
