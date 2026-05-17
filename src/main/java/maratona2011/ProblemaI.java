package maratona2011;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * Problema I - Incidente em Atlantida (Maratona SBC 2011)
 *
 * Dr. Quem precisa ir de (XQ,YQ) ate (XP,YP). Pode andar (custa
 * distancia euclidiana) mas paredes (segmentos) bloqueiam. Pode usar
 * ate T teletransportes; cada teletransporte vai de uma cabine para
 * outra com linha de visao desobstruida (sem distancia caminhada,
 * mas consome 1 dos T usos).
 *
 * Algoritmo:
 *  1) Construir grafo de visibilidade. Vertices: start, portal,
 *     cabines, e extremidades de cada parede. Arestas: par de pontos
 *     que se "veem" (segmento entre eles nao cruza propriamente
 *     nenhuma parede); peso = distancia euclidiana.
 *  2) Para cada no em {start, portal, cabines}, rodar Dijkstra no
 *     grafo de visibilidade -> matriz walkDist[i][j].
 *  3) Construir grafo de alto nivel com nos {start, portal, cabines}:
 *     - arestas de caminhada (peso = walkDist[i][j])
 *     - arestas de teletransporte (entre cabines com linha de visao;
 *       peso 0; consome 1 teletransporte).
 *  4) Dijkstra modificado com estado (no, teleports_usados <= T).
 *
 * Complexidades (M <= 50 paredes, C <= 50 cabines, T <= 50):
 *  - V_vis ~ 2*M + C + 2 <= 152. Visibilidade: O(V^2 * M) ~ 1.2M.
 *  - Dijkstra denso: O(V^2). Repetido para C+2 fontes: O((C+2) * V^2).
 *  - Dijkstra com estado: O((C+2)*(T+1) * log * arestas) trivial.
 *
 * Tudo isto roda em alguns milissegundos.
 */
public final class ProblemaI {

    private ProblemaI() {}

    /** Coordenadas dos pontos chave; resolve a menor distancia caminhada. */
    public static double resolver(int t, int[][] paredes, int[][] cabines,
                                  int xq, int yq, int xp, int yp) {
        int C = cabines.length;
        int M = paredes.length;

        // Conjunto de vertices do grafo de visibilidade.
        // Ordem: 0=start, 1=portal, 2..C+1=cabines, C+2..=endpoints de paredes
        int V = 2 + C + 2 * M;
        double[][] px = new double[V][1]; // hack para usar tupla
        long[][] coord = new long[V][2];  // x,y inteiros
        coord[0] = new long[]{xq, yq};
        coord[1] = new long[]{xp, yp};
        for (int i = 0; i < C; i++) {
            coord[2 + i] = new long[]{cabines[i][0], cabines[i][1]};
        }
        for (int i = 0; i < M; i++) {
            coord[2 + C + 2 * i] = new long[]{paredes[i][0], paredes[i][1]};
            coord[2 + C + 2 * i + 1] = new long[]{paredes[i][2], paredes[i][3]};
        }

        // Visibilidade para CAMINHADA: segmento eh visivel se nao
        // cruza o INTERIOR de qualquer parede (tocar endpoints eh OK).
        boolean[][] visWalk = new boolean[V][V];
        // Linha de visao para TELETRANSPORTE: bloqueia se segmento
        // toca QUALQUER ponto da parede, incluindo endpoints.
        boolean[][] visTele = new boolean[V][V];
        for (int i = 0; i < V; i++) {
            for (int j = i + 1; j < V; j++) {
                boolean okW = visibleWalk(coord[i][0], coord[i][1],
                                          coord[j][0], coord[j][1], paredes);
                boolean okT = visibleSight(coord[i][0], coord[i][1],
                                           coord[j][0], coord[j][1], paredes);
                visWalk[i][j] = okW; visWalk[j][i] = okW;
                visTele[i][j] = okT; visTele[j][i] = okT;
            }
        }

        // Dijkstra denso para cada no em {start, portal, cabines}.
        int H = 2 + C; // numero de nos "altos"
        double[][] walk = new double[H][H];
        for (int s = 0; s < H; s++) {
            double[] d = dijkstraDense(s, V, visWalk, coord);
            for (int t2 = 0; t2 < H; t2++) walk[s][t2] = d[t2];
        }

        // Dijkstra com estado (no, teleports_usados).
        // Estado idx = h * (T+1) + k
        int states = H * (t + 1);
        double[] dist = new double[states];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        PriorityQueue<double[]> pq = new PriorityQueue<>(
                (a, b) -> Double.compare(a[0], b[0]));
        dist[0 * (t + 1) + 0] = 0.0;
        pq.add(new double[]{0.0, 0, 0});
        double best = Double.POSITIVE_INFINITY;
        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            double cd = cur[0];
            int u = (int) cur[1];
            int k = (int) cur[2];
            int uIdx = u * (t + 1) + k;
            if (cd > dist[uIdx]) continue;
            if (u == 1) {
                if (cd < best) best = cd;
            }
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
        }
        // Pega o melhor para o portal em qualquer numero de teleports.
        for (int k = 0; k <= t; k++) {
            int idx = 1 * (t + 1) + k;
            if (dist[idx] < best) best = dist[idx];
        }
        return best;
    }

    /** Dijkstra denso O(V^2) no grafo de visibilidade. */
    private static double[] dijkstraDense(int src, int V, boolean[][] vis,
                                          long[][] coord) {
        double[] d = new double[V];
        boolean[] used = new boolean[V];
        Arrays.fill(d, Double.POSITIVE_INFINITY);
        d[src] = 0.0;
        for (int it = 0; it < V; it++) {
            int u = -1;
            double best = Double.POSITIVE_INFINITY;
            for (int i = 0; i < V; i++) {
                if (!used[i] && d[i] < best) { best = d[i]; u = i; }
            }
            if (u == -1) break;
            used[u] = true;
            for (int v = 0; v < V; v++) {
                if (used[v] || !vis[u][v]) continue;
                double w = distEucl(coord[u], coord[v]);
                if (d[u] + w < d[v]) d[v] = d[u] + w;
            }
        }
        return d;
    }

    private static double distEucl(long[] a, long[] b) {
        double dx = a[0] - b[0], dy = a[1] - b[1];
        return Math.sqrt(dx * dx + dy * dy);
    }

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
     * Assume que cabines nao estao sobre paredes (P, Q distintos dos
     * endpoints de paredes).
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

    private static long cross(long ox, long oy, long ax, long ay, long bx, long by) {
        return (ax - ox) * (by - oy) - (ay - oy) * (bx - ox);
    }

    /**
     * Cruzamento estritamente interior: existe um ponto comum estritamente
     * dentro do interior de ambos os segmentos.
     */
    private static boolean crossesInterior(long x1, long y1, long x2, long y2,
                                           long x3, long y3, long x4, long y4) {
        long d1 = cross(x3, y3, x4, y4, x1, y1);
        long d2 = cross(x3, y3, x4, y4, x2, y2);
        long d3 = cross(x1, y1, x2, y2, x3, y3);
        long d4 = cross(x1, y1, x2, y2, x4, y4);
        return (d1 > 0 && d2 < 0 || d1 < 0 && d2 > 0)
            && (d3 > 0 && d4 < 0 || d3 < 0 && d4 > 0);
    }

    /**
     * Verifica se ha QUALQUER ponto comum entre os segmentos PQ e CD.
     * Inclui toques em endpoints (do segmento ou da parede).
     * Caso colinear com sobreposicao tambem retorna true.
     */
    private static boolean touchesSegment(long x1, long y1, long x2, long y2,
                                          long x3, long y3, long x4, long y4) {
        long d1 = cross(x3, y3, x4, y4, x1, y1);
        long d2 = cross(x3, y3, x4, y4, x2, y2);
        long d3 = cross(x1, y1, x2, y2, x3, y3);
        long d4 = cross(x1, y1, x2, y2, x4, y4);
        if ((d1 > 0 && d2 < 0 || d1 < 0 && d2 > 0)
            && (d3 > 0 && d4 < 0 || d3 < 0 && d4 > 0)) return true;
        if (d1 == 0 && onSeg(x3, y3, x4, y4, x1, y1)) return true;
        if (d2 == 0 && onSeg(x3, y3, x4, y4, x2, y2)) return true;
        if (d3 == 0 && onSeg(x1, y1, x2, y2, x3, y3)) return true;
        if (d4 == 0 && onSeg(x1, y1, x2, y2, x4, y4)) return true;
        return false;
    }

    /** Assume (px,py) colinear com AB. Retorna true se esta no segmento AB. */
    private static boolean onSeg(long ax, long ay, long bx, long by, long px, long py) {
        return Math.min(ax, bx) <= px && px <= Math.max(ax, bx)
            && Math.min(ay, by) <= py && py <= Math.max(ay, by);
    }
}
