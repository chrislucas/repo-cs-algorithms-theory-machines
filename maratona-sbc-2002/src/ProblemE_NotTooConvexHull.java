import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Locale;

/**
 * Problema E - Not Too Convex Hull (Maratona SBC / ICPC 2002).
 *
 * <p>Temos um prego "origem" e N-1 outros pregos. Usamos B elasticos formando B
 * poligonos convexos que: cobrem todos os pregos, so se tocam na origem, tem ao
 * menos 3 vertices, e minimizam a area total.
 *
 * <p><b>Observacao chave:</b> a origem NAO pertence ao fecho convexo dos demais
 * pregos, ou seja, fica no <b>interior</b> dele (um unico elastico em volta de
 * todos NAO tocaria a origem). Logo os pregos circundam a origem por todo o giro
 * de 360&deg;. Como cada elastico precisa tocar a origem e os poligonos so podem
 * se tocar nela, cada elastico envolve um conjunto <b>angularmente contiguo</b>
 * de pregos (um "leque" a partir da origem); leques vizinhos ficam separados pelo
 * vazio angular entre eles. Portanto:
 * <ol>
 *   <li>ordenamos os pregos pelo angulo em torno da origem (giro completo);</li>
 *   <li>particionamos esse ciclo em B arcos contiguos, cada um com &ge; 2 pregos
 *       (para formar, com a origem, um poligono de &ge; 3 vertices);</li>
 *   <li>o custo de um arco e a area do fecho convexo de {origem} &cup; arco.</li>
 * </ol>
 * Como a particao e <b>circular</b>, fixamos cada possivel inicio do primeiro
 * arco e resolvemos uma DP linear; tomamos o melhor entre todos os inicios.
 *
 * <p>Complexidade: areas de arcos em O(K&sup3;); DP circular em O(K &middot; B
 * &middot; K&sup2;). Com K = N-1 &le; 100 e B &le; 50, roda rapido.
 */
public final class ProblemE_NotTooConvexHull {

    private ProblemE_NotTooConvexHull() {
    }

    private static final double INFINITY = Double.POSITIVE_INFINITY;

    /**
     * Menor area total das B embalagens.
     *
     * @param bands numero de elasticos B
     * @param xs    coordenadas x dos pregos (xs[0], ys[0] e a origem)
     * @param ys    coordenadas y dos pregos
     * @return area minima total
     */
    public static double minimumTotalArea(int bands, long[] xs, long[] ys) {
        // Coordenadas relativas a origem (que passa a ser o ponto (0,0)),
        // ordenadas pelo angulo polar -> ordem em que os pregos giram em volta.
        long[][] sorted = sortByAngleAroundOrigin(xs, ys);
        long[] px = sorted[0];
        long[] py = sorted[1];
        int pointCount = px.length;

        // Duplicamos a sequencia para tratar arcos que cruzam o "fim do circulo".
        long[] doubledX = new long[2 * pointCount];
        long[] doubledY = new long[2 * pointCount];
        for (int i = 0; i < pointCount; i++) {
            doubledX[i] = doubledX[i + pointCount] = px[i];
            doubledY[i] = doubledY[i + pointCount] = py[i];
        }

        double[][] arcArea = precomputeArcAreas(doubledX, doubledY, pointCount);
        return solveCircularPartition(bands, pointCount, arcArea);
    }

    /** Ordena os pregos (exceto a origem) pelo angulo polar ao redor da origem. */
    private static long[][] sortByAngleAroundOrigin(long[] xs, long[] ys) {
        long originX = xs[0];
        long originY = ys[0];
        int count = xs.length - 1;

        long[] relX = new long[count];
        long[] relY = new long[count];
        Integer[] order = new Integer[count];
        double[] angle = new double[count];
        for (int i = 0; i < count; i++) {
            relX[i] = xs[i + 1] - originX;
            relY[i] = ys[i + 1] - originY;
            angle[i] = Math.atan2(relY[i], relX[i]);
            order[i] = i;
        }
        Arrays.sort(order, (a, b) -> Double.compare(angle[a], angle[b]));

        long[] sortedX = new long[count];
        long[] sortedY = new long[count];
        for (int k = 0; k < count; k++) {
            sortedX[k] = relX[order[k]];
            sortedY[k] = relY[order[k]];
        }
        return new long[][]{sortedX, sortedY};
    }

    /**
     * arcArea[a][b] = area do fecho convexo de {origem} e dos pregos nas posicoes
     * a..b do vetor duplicado (apenas arcos de comprimento &le; K sao usados).
     */
    private static double[][] precomputeArcAreas(long[] doubledX, long[] doubledY, int pointCount) {
        int doubledSize = 2 * pointCount;
        double[][] arcArea = new double[doubledSize][doubledSize];
        for (int a = 0; a < doubledSize; a++) {
            int maxB = Math.min(a + pointCount - 1, doubledSize - 1);
            for (int b = a; b <= maxB; b++) {
                arcArea[a][b] = convexHullArea(doubledX, doubledY, a, b);
            }
        }
        return arcArea;
    }

    /** Area do fecho convexo da origem (0,0) com os pregos nas posicoes [a, b]. */
    private static double convexHullArea(long[] px, long[] py, int a, int b) {
        int size = b - a + 2; // pregos do arco + a origem
        long[][] points = new long[size][2];
        points[0][0] = 0;
        points[0][1] = 0; // origem
        for (int i = a; i <= b; i++) {
            points[i - a + 1][0] = px[i];
            points[i - a + 1][1] = py[i];
        }
        return polygonArea(convexHull(points));
    }

    /** Fecho convexo por monotone chain. */
    private static long[][] convexHull(long[][] points) {
        Arrays.sort(points, (a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : Long.compare(a[1], b[1]));
        int n = points.length;
        if (n < 3) {
            return points;
        }
        long[][] hull = new long[2 * n][2];
        int k = 0;
        for (int i = 0; i < n; i++) { // cadeia inferior
            while (k >= 2 && cross(hull[k - 2], hull[k - 1], points[i]) <= 0) {
                k--;
            }
            hull[k++] = points[i];
        }
        int lower = k + 1;
        for (int i = n - 2; i >= 0; i--) { // cadeia superior
            while (k >= lower && cross(hull[k - 2], hull[k - 1], points[i]) <= 0) {
                k--;
            }
            hull[k++] = points[i];
        }
        return Arrays.copyOf(hull, k - 1); // remove repeticao do ponto inicial
    }

    private static long cross(long[] o, long[] a, long[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }

    /** Area de um poligono pelo metodo do cadarco (shoelace). */
    private static double polygonArea(long[][] polygon) {
        long twiceArea = 0;
        int n = polygon.length;
        for (int i = 0; i < n; i++) {
            long[] current = polygon[i];
            long[] next = polygon[(i + 1) % n];
            twiceArea += current[0] * next[1] - next[0] * current[1];
        }
        return Math.abs(twiceArea) / 2.0;
    }

    /**
     * Resolve a particao circular: para cada possivel inicio do primeiro arco,
     * faz uma DP linear sobre os K pregos comecando ali e mantem o melhor total.
     */
    private static double solveCircularPartition(int bands, int pointCount, double[][] arcArea) {
        double best = INFINITY;
        for (int start = 0; start < pointCount; start++) {
            best = Math.min(best, partitionFromStart(start, bands, pointCount, arcArea));
        }
        return best;
    }

    /**
     * DP linear: dp[b][t] = menor area usando b arcos para os primeiros t pregos
     * a partir de {@code start}. Cada arco precisa ter ao menos 2 pregos.
     */
    private static double partitionFromStart(int start, int bands, int pointCount, double[][] arcArea) {
        double[][] dp = new double[bands + 1][pointCount + 1];
        for (double[] row : dp) {
            Arrays.fill(row, INFINITY);
        }
        dp[0][0] = 0.0;

        for (int b = 1; b <= bands; b++) {
            for (int t = 2 * b; t <= pointCount; t++) {
                for (int u = 2 * (b - 1); u <= t - 2; u++) {
                    if (dp[b - 1][u] == INFINITY) {
                        continue;
                    }
                    double candidate = dp[b - 1][u] + arcArea[start + u][start + t - 1];
                    if (candidate < dp[b][t]) {
                        dp[b][t] = candidate;
                    }
                }
            }
        }
        return dp[bands][pointCount];
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        FastReader in = new FastReader(System.in);
        StringBuilder out = new StringBuilder();
        while (true) {
            int bands = in.nextInt();
            int nails = in.nextInt();
            if (bands == 0 && nails == 0) {
                break;
            }
            long[] xs = new long[nails];
            long[] ys = new long[nails];
            for (int i = 0; i < nails; i++) {
                xs[i] = in.nextInt();
                ys[i] = in.nextInt();
            }
            double area = minimumTotalArea(bands, xs, ys);
            out.append(String.format(Locale.US, "%.2f", area)).append('\n');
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
