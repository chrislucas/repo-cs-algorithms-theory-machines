import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * Problema C - Will Indiana Jones Get There? (Maratona SBC / ICPC 2002).
 *
 * <p>Indiana caminha sobre muros (segmentos no plano). Para passar de um muro a
 * outro que nao se toca, ele apoia uma tabua que precisa ser pelo menos tao
 * comprida quanto a distancia entre os dois muros. Ele carrega UMA tabua, entao
 * o comprimento necessario e o <b>maior salto</b> ao longo do caminho. Queremos
 * o caminho que <b>minimiza esse maior salto</b> entre o muro inicial e o muro
 * do refem.
 *
 * <p>Modelamos um grafo: cada muro e um vertice; o peso da aresta entre dois
 * muros e a menor distancia entre os dois segmentos (0 se eles se tocam). O
 * comprimento minimo da tabua e o <b>caminho minimax</b> (gargalo) entre o muro
 * 0 e o muro 1. Resolvemos com um Dijkstra/Prim denso, em que o custo de chegar
 * a um vertice e o maior peso na melhor rota ate ele.
 *
 * <p>Complexidade: O(N&sup2;) para o Prim denso (N &le; 1000), com cada
 * distancia segmento-segmento calculada em O(1).
 */
public final class ProblemC_IndianaJones {

    private ProblemC_IndianaJones() {
    }

    /** Segmento de reta dado pelos dois extremos. */
    public static final class Segment {
        final double ax, ay, bx, by;

        public Segment(double ax, double ay, double bx, double by) {
            this.ax = ax;
            this.ay = ay;
            this.bx = bx;
            this.by = by;
        }
    }

    /**
     * Comprimento minimo da tabua para ir do muro 0 (Indiana) ao muro 1 (refem).
     *
     * @param walls segmentos; walls[0] e o muro inicial, walls[1] o do refem
     * @return comprimento minimo da tabua (gargalo minimo do caminho)
     */
    public static double minimumBoardLength(Segment[] walls) {
        int n = walls.length;

        // bottleneck[v] = menor "maior salto" conhecido para chegar de 0 ate v.
        double[] bottleneck = new double[n];
        boolean[] settled = new boolean[n];
        java.util.Arrays.fill(bottleneck, Double.POSITIVE_INFINITY);
        bottleneck[0] = 0.0;

        // Prim/Dijkstra denso: a cada passo fixamos o vertice nao resolvido de
        // menor gargalo e relaxamos os demais.
        for (int iteration = 0; iteration < n; iteration++) {
            int current = pickClosestUnsettled(bottleneck, settled);
            if (current == -1) {
                break;
            }
            settled[current] = true;
            relaxNeighbours(current, walls, bottleneck, settled);
        }
        return bottleneck[1];
    }

    private static int pickClosestUnsettled(double[] bottleneck, boolean[] settled) {
        int best = -1;
        double bestValue = Double.POSITIVE_INFINITY;
        for (int v = 0; v < bottleneck.length; v++) {
            if (!settled[v] && bottleneck[v] < bestValue) {
                bestValue = bottleneck[v];
                best = v;
            }
        }
        return best;
    }

    private static void relaxNeighbours(int current, Segment[] walls,
                                        double[] bottleneck, boolean[] settled) {
        for (int v = 0; v < walls.length; v++) {
            if (settled[v]) {
                continue;
            }
            double jump = segmentDistance(walls[current], walls[v]);
            // O custo para chegar em v passando por current e o maior salto da rota.
            double candidate = Math.max(bottleneck[current], jump);
            if (candidate < bottleneck[v]) {
                bottleneck[v] = candidate;
            }
        }
    }

    // ----------------------- Geometria -----------------------

    /** Menor distancia euclidiana entre dois segmentos (0 se eles se cruzam/tocam). */
    static double segmentDistance(Segment s, Segment t) {
        if (segmentsIntersect(s.ax, s.ay, s.bx, s.by, t.ax, t.ay, t.bx, t.by)) {
            return 0.0;
        }
        double best = pointToSegment(s.ax, s.ay, t);
        best = Math.min(best, pointToSegment(s.bx, s.by, t));
        best = Math.min(best, pointToSegment(t.ax, t.ay, s));
        best = Math.min(best, pointToSegment(t.bx, t.by, s));
        return best;
    }

    /** Distancia de um ponto (px,py) ao segmento. */
    private static double pointToSegment(double px, double py, Segment seg) {
        double dx = seg.bx - seg.ax;
        double dy = seg.by - seg.ay;
        double lengthSquared = dx * dx + dy * dy;
        double projection = lengthSquared == 0
                ? 0.0
                : ((px - seg.ax) * dx + (py - seg.ay) * dy) / lengthSquared;
        projection = Math.max(0.0, Math.min(1.0, projection)); // limita ao segmento
        double closestX = seg.ax + projection * dx;
        double closestY = seg.ay + projection * dy;
        return Math.hypot(px - closestX, py - closestY);
    }

    /** Teste de interseccao de segmentos por orientacoes (com casos colineares). */
    private static boolean segmentsIntersect(double ax, double ay, double bx, double by,
                                             double cx, double cy, double dx, double dy) {
        int o1 = orientation(ax, ay, bx, by, cx, cy);
        int o2 = orientation(ax, ay, bx, by, dx, dy);
        int o3 = orientation(cx, cy, dx, dy, ax, ay);
        int o4 = orientation(cx, cy, dx, dy, bx, by);

        if (o1 != o2 && o3 != o4) {
            return true;
        }
        // Colinear e dentro do segmento.
        if (o1 == 0 && onSegment(ax, ay, bx, by, cx, cy)) return true;
        if (o2 == 0 && onSegment(ax, ay, bx, by, dx, dy)) return true;
        if (o3 == 0 && onSegment(cx, cy, dx, dy, ax, ay)) return true;
        if (o4 == 0 && onSegment(cx, cy, dx, dy, bx, by)) return true;
        return false;
    }

    private static int orientation(double ax, double ay, double bx, double by, double px, double py) {
        double cross = (bx - ax) * (py - ay) - (by - ay) * (px - ax);
        if (cross > 1e-9) return 1;
        if (cross < -1e-9) return -1;
        return 0;
    }

    private static boolean onSegment(double ax, double ay, double bx, double by, double px, double py) {
        return Math.min(ax, bx) - 1e-9 <= px && px <= Math.max(ax, bx) + 1e-9
                && Math.min(ay, by) - 1e-9 <= py && py <= Math.max(ay, by) + 1e-9;
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        FastReader in = new FastReader(System.in);
        StringBuilder out = new StringBuilder();
        while (true) {
            int n = in.nextInt();
            if (n == 0) {
                break;
            }
            Segment[] walls = new Segment[n];
            for (int i = 0; i < n; i++) {
                int x = in.nextInt();
                int y = in.nextInt();
                int length = in.nextInt();
                walls[i] = buildWall(x, y, length);
            }
            double answer = minimumBoardLength(walls);
            out.append(String.format(Locale.US, "%.2f", answer)).append('\n');
        }
        System.out.print(out);
    }

    /** Constroi o segmento: L&gt;0 vai para leste; L&lt;0 vai para o norte. */
    private static Segment buildWall(int x, int y, int length) {
        if (length > 0) {
            return new Segment(x, y, x + length, y);       // Oeste-Leste
        }
        return new Segment(x, y, x, y - length);            // Sul-Norte (|L| = -length)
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
