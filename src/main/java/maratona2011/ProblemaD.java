package maratona2011;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * Problema D - Desvio de rua (Maratona SBC 2011)
 *
 * Cidade com N cruzamentos e M ruas (de mao unica T=1 ou mao dupla T=2).
 * A primeira rua sera fechada. Determinar:
 *  '-' nada precisa mudar (continua fortemente conexo apos remocao)
 *  '*' impossivel (grafo nao orientado fica desconexo)
 *  '1' suficiente inverter algumas ruas de mao unica
 *  '2' eh necessario converter alguma mao unica em dupla
 *
 * Algoritmo:
 *  1) Remover a primeira rua. Construir digrafo D (dupla = duas arestas).
 *  2) Se o grafo subjacente (nao direcionado) esta desconexo -> '*'.
 *  3) Senao, se D eh fortemente conexo -> '-'.
 *  4) Senao, comprimir D em condensacao (SCCs). Cada aresta entre
 *     SCCs distintas eh uma rua de mao unica (duplas estao dentro de
 *     uma mesma SCC). Tomar o multigrafo nao-direcionado da condensacao.
 *     Pelo teorema de Robbins, podemos orienta-las para tornar a
 *     condensacao fortemente conexa SE E SOMENTE SE este multigrafo
 *     for 2-aresta-conexo (nao tiver pontes). Se sim -> '1', senao '2'.
 *
 * Complexidade: O(N + M) tempo e espaco para SCC e pontes.
 */
public final class ProblemaD {

    private ProblemaD() {}

    /**
     * @param n numero de cruzamentos
     * @param ruas array de ruas (a,b,t); a primeira eh a interditada.
     *             t==1 mao unica A->B; t==2 mao dupla.
     */
    public static char resolver(int n, int[][] ruas) {
        int m = ruas.length;
        if (m == 0) {
            // sem ruas, mais de um vertice => desconexo
            return n <= 1 ? '-' : '*';
        }

        // Listas para o digrafo (ignorando ruas[0]).
        List<int[]>[] adjDir = newAdj(n + 1); // adj direcionado (u -> v)
        // Para subjacente: edges entre u,v (ignorando direcao)
        List<int[]>[] adjUnd = newAdj(n + 1);

        for (int i = 1; i < m; i++) {
            int a = ruas[i][0], b = ruas[i][1], t = ruas[i][2];
            // direcionado
            adjDir[a].add(new int[]{b});
            if (t == 2) {
                adjDir[b].add(new int[]{a});
            }
            // nao direcionado (uma entrada para cada lado)
            adjUnd[a].add(new int[]{b});
            adjUnd[b].add(new int[]{a});
        }

        // (2) Conectividade do subjacente
        if (!isConnectedUndirected(n, adjUnd)) return '*';

        // (3) D fortemente conexo?
        if (isStronglyConnected(n, adjDir)) return '-';

        // (4) Computar SCCs de D, construir condensacao como multigrafo
        //     nao direcionado, e verificar 2-aresta-conexidade (sem pontes).
        int[] comp = scc(n, adjDir);
        int nComp = 0;
        for (int v = 1; v <= n; v++) if (comp[v] + 1 > nComp) nComp = comp[v] + 1;

        // Construir lista de arestas entre componentes a partir de cada rua original
        // (excluindo a primeira). Como dupla esta dentro de SCCs (pois 2-conectada),
        // somente unicas podem cruzar.
        List<int[]>[] condAdj = newAdj(nComp);
        int edgeId = 0;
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
    }

    @SuppressWarnings("unchecked")
    private static List<int[]>[] newAdj(int n) {
        List<int[]>[] a = new List[n];
        for (int i = 0; i < n; i++) a[i] = new ArrayList<>();
        return a;
    }

    private static boolean isConnectedUndirected(int n, List<int[]>[] adj) {
        boolean[] vis = new boolean[n + 1];
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(1);
        vis[1] = true;
        int count = 1;
        while (!stack.isEmpty()) {
            int u = stack.pop();
            for (int[] e : adj[u]) {
                int v = e[0];
                if (!vis[v]) {
                    vis[v] = true;
                    count++;
                    stack.push(v);
                }
            }
        }
        return count == n;
    }

    private static boolean isStronglyConnected(int n, List<int[]>[] adj) {
        if (n <= 1) return true;
        boolean[] vis = new boolean[n + 1];
        dfsIter(1, adj, vis);
        for (int v = 1; v <= n; v++) if (!vis[v]) return false;

        // Reverso
        List<int[]>[] rev = newAdj(n + 1);
        for (int u = 1; u <= n; u++)
            for (int[] e : adj[u]) rev[e[0]].add(new int[]{u});
        Arrays.fill(vis, false);
        dfsIter(1, rev, vis);
        for (int v = 1; v <= n; v++) if (!vis[v]) return false;
        return true;
    }

    private static void dfsIter(int s, List<int[]>[] adj, boolean[] vis) {
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(s);
        vis[s] = true;
        while (!stack.isEmpty()) {
            int u = stack.pop();
            for (int[] e : adj[u]) {
                int v = e[0];
                if (!vis[v]) {
                    vis[v] = true;
                    stack.push(v);
                }
            }
        }
    }

    /** Kosaraju para computar SCCs. comp[v] = id (0-indexed) da SCC. */
    private static int[] scc(int n, List<int[]>[] adj) {
        boolean[] vis = new boolean[n + 1];
        int[] order = new int[n];
        int[] orderIdx = {0};
        for (int v = 1; v <= n; v++) {
            if (!vis[v]) dfsOrder(v, adj, vis, order, orderIdx);
        }
        List<int[]>[] rev = newAdj(n + 1);
        for (int u = 1; u <= n; u++)
            for (int[] e : adj[u]) rev[e[0]].add(new int[]{u});

        int[] comp = new int[n + 1];
        Arrays.fill(comp, -1);
        int cid = 0;
        for (int i = order.length - 1; i >= 0; i--) {
            int v = order[i];
            if (comp[v] == -1) {
                fillComp(v, rev, comp, cid);
                cid++;
            }
        }
        return comp;
    }

    private static void dfsOrder(int s, List<int[]>[] adj, boolean[] vis,
                                 int[] order, int[] idx) {
        // DFS iterativo com pos-ordem
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{s, 0});
        vis[s] = true;
        while (!stack.isEmpty()) {
            int[] top = stack.peek();
            int u = top[0], i = top[1];
            List<int[]> list = adj[u];
            if (i < list.size()) {
                top[1] = i + 1;
                int v = list.get(i)[0];
                if (!vis[v]) {
                    vis[v] = true;
                    stack.push(new int[]{v, 0});
                }
            } else {
                stack.pop();
                order[idx[0]++] = u;
            }
        }
    }

    private static void fillComp(int s, List<int[]>[] adj, int[] comp, int cid) {
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(s);
        comp[s] = cid;
        while (!stack.isEmpty()) {
            int u = stack.pop();
            for (int[] e : adj[u]) {
                int v = e[0];
                if (comp[v] == -1) {
                    comp[v] = cid;
                    stack.push(v);
                }
            }
        }
    }

    /**
     * Verifica se o multigrafo nao-direcionado tem pelo menos uma ponte.
     * adj[u] = lista de {v, edgeId}. Aresta eh ponte se for a unica
     * conexao (em termos de ids) entre as duas SCCs.
     */
    private static boolean hasBridge(int n, List<int[]>[] adj) {
        int[] disc = new int[n];
        int[] low = new int[n];
        Arrays.fill(disc, -1);
        int[] timer = {0};
        for (int v = 0; v < n; v++) {
            if (disc[v] == -1) {
                if (bridgeDfs(v, adj, disc, low, timer)) return true;
            }
        }
        return false;
    }

    /** DFS iterativo de pontes, retorna true se achar alguma. */
    private static boolean bridgeDfs(int root, List<int[]>[] adj,
                                     int[] disc, int[] low, int[] timer) {
        Deque<int[]> stack = new ArrayDeque<>(); // {u, parentEdgeId, idx}
        disc[root] = low[root] = timer[0]++;
        stack.push(new int[]{root, -1, 0});
        while (!stack.isEmpty()) {
            int[] top = stack.peek();
            int u = top[0], pe = top[1], i = top[2];
            List<int[]> list = adj[u];
            if (i < list.size()) {
                top[2] = i + 1;
                int v = list.get(i)[0];
                int eid = list.get(i)[1];
                if (eid == pe) continue; // mesma aresta do pai
                if (disc[v] == -1) {
                    disc[v] = low[v] = timer[0]++;
                    stack.push(new int[]{v, eid, 0});
                } else {
                    if (disc[v] < low[u]) low[u] = disc[v];
                }
            } else {
                stack.pop();
                if (!stack.isEmpty()) {
                    int[] parent = stack.peek();
                    int pu = parent[0];
                    if (low[u] < low[pu]) low[pu] = low[u];
                    if (low[u] > disc[pu]) {
                        // aresta (pu,u) eh ponte
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
