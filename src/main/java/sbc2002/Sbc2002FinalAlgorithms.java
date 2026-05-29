package sbc2002;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Soluções (sem I/O) para os problemas A-H da Final Sul-Americana ACM ICPC 2002.
 *
 * <p>Cada método recebe estruturas já parseadas e devolve a resposta do problema.
 */
public final class Sbc2002FinalAlgorithms {

    private Sbc2002FinalAlgorithms() {
        // Utility class.
    }

    // =========================================================
    // Problem A - Grandpa's Rubik Cube
    // =========================================================

    // Para a face f, quais faces adjacentes têm uma borda deslocada pela rotação de f.
    // Índices 1..6 conforme o enunciado.
    private static final int[][] ROTATE_NEIGHBOR = {
        {0, 0, 0, 0},
        {4, 5, 2, 6},
        {1, 5, 3, 6},
        {2, 5, 4, 6},
        {3, 5, 1, 6},
        {1, 4, 3, 2},
        {1, 2, 3, 4}
    };

    // Qual borda orientada (1..4) de cada face adjacente é afetada.
    private static final int[][] ROTATE_EDGE = {
        {0, 0, 0, 0},
        {2, 4, 4, 4},
        {2, 3, 4, 1},
        {2, 2, 4, 2},
        {2, 1, 4, 3},
        {1, 1, 1, 1},
        {3, 3, 3, 3}
    };

    /**
     * Verifica se a lista de rotações leva a um cubo "vencedor" (todas as 6 faces uniformes).
     *
     * @param netRows 9 linhas da representação do cubo:
     *                <ul>
     *                <li>linhas 0..2: face 5 (3 chars cada)</li>
     *                <li>linhas 3..5: faces 1..4 lado a lado (12 chars cada)</li>
     *                <li>linhas 6..8: face 6 (3 chars cada)</li>
     *                </ul>
     * @param rotations lista de rotações (positiva = horário, negativa = anti-horário)
     */
    public static boolean grandpaRubikWins(String[] netRows, int[] rotations) {
        if (netRows.length != 9) {
            throw new IllegalArgumentException("A representação da rede deve ter exatamente 9 linhas.");
        }
        char[][][] cube = parseCubeFromNet(netRows);
        for (int move : rotations) {
            if (move == 0) {
                continue;
            }
            int face = Math.abs(move);
            int clockwiseTimes = move > 0 ? 1 : 3; // anti-horário = 3x horário
            for (int t = 0; t < clockwiseTimes; t++) {
                rotateFaceClockwise(cube, face);
            }
        }
        return allFacesUniform(cube);
    }

    private static char[][][] parseCubeFromNet(String[] netRows) {
        char[][][] cube = new char[7][3][3];

        for (int r = 0; r < 3; r++) {
            String row = sanitizeRow(netRows[r], 3);
            for (int c = 0; c < 3; c++) {
                cube[5][r][c] = row.charAt(c);
            }
        }
        for (int r = 0; r < 3; r++) {
            String row = sanitizeRow(netRows[3 + r], 12);
            for (int c = 0; c < 3; c++) {
                cube[1][r][c] = row.charAt(c);
                cube[2][r][c] = row.charAt(3 + c);
                cube[3][r][c] = row.charAt(6 + c);
                cube[4][r][c] = row.charAt(9 + c);
            }
        }
        for (int r = 0; r < 3; r++) {
            String row = sanitizeRow(netRows[6 + r], 3);
            for (int c = 0; c < 3; c++) {
                cube[6][r][c] = row.charAt(c);
            }
        }
        return cube;
    }

    private static String sanitizeRow(String row, int expectedLength) {
        String clean = row.replace(" ", "").trim();
        if (clean.length() != expectedLength) {
            throw new IllegalArgumentException(
                "Linha inválida. Esperado " + expectedLength + " símbolos e obtido " + clean.length()
            );
        }
        return clean;
    }

    private static void rotateFaceClockwise(char[][][] cube, int face) {
        rotateOwnFaceClockwise(cube[face]);

        char[][] edges = new char[4][3];
        for (int i = 0; i < 4; i++) {
            int neighborFace = ROTATE_NEIGHBOR[face][i];
            int edgeType = ROTATE_EDGE[face][i];
            edges[i] = readOrientedEdge(cube[neighborFace], edgeType);
        }
        // Rotação horária: borda i recebe a borda i-1 (com orientação já normalizada).
        for (int i = 0; i < 4; i++) {
            int neighborFace = ROTATE_NEIGHBOR[face][i];
            int edgeType = ROTATE_EDGE[face][i];
            int from = (i + 3) & 3;
            writeOrientedEdge(cube[neighborFace], edgeType, edges[from]);
        }
    }

    private static void rotateOwnFaceClockwise(char[][] face) {
        char[][] copy = new char[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                copy[c][2 - r] = face[r][c];
            }
        }
        for (int r = 0; r < 3; r++) {
            System.arraycopy(copy[r], 0, face[r], 0, 3);
        }
    }

    /**
     * Borda orientada:
     * 1: (0,2)->(0,0), 2: (2,2)->(0,2), 3: (2,0)->(2,2), 4: (0,0)->(2,0)
     */
    private static char[] readOrientedEdge(char[][] face, int edgeType) {
        return switch (edgeType) {
            case 1 -> new char[] {face[0][2], face[0][1], face[0][0]};
            case 2 -> new char[] {face[2][2], face[1][2], face[0][2]};
            case 3 -> new char[] {face[2][0], face[2][1], face[2][2]};
            case 4 -> new char[] {face[0][0], face[1][0], face[2][0]};
            default -> throw new IllegalArgumentException("Tipo de borda inválido: " + edgeType);
        };
    }

    private static void writeOrientedEdge(char[][] face, int edgeType, char[] edge) {
        switch (edgeType) {
            case 1 -> {
                face[0][2] = edge[0];
                face[0][1] = edge[1];
                face[0][0] = edge[2];
            }
            case 2 -> {
                face[2][2] = edge[0];
                face[1][2] = edge[1];
                face[0][2] = edge[2];
            }
            case 3 -> {
                face[2][0] = edge[0];
                face[2][1] = edge[1];
                face[2][2] = edge[2];
            }
            case 4 -> {
                face[0][0] = edge[0];
                face[1][0] = edge[1];
                face[2][0] = edge[2];
            }
            default -> throw new IllegalArgumentException("Tipo de borda inválido: " + edgeType);
        }
    }

    private static boolean allFacesUniform(char[][][] cube) {
        for (int face = 1; face <= 6; face++) {
            char color = cube[face][0][0];
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (cube[face][r][c] != color) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // =========================================================
    // Problem B - This Sentence is False
    // =========================================================

    public record SentenceAnalysis(boolean consistent, int maxTrueSentences) {}

    /**
     * Resolve o documento de sentenças.
     *
     * @param referredSentenceIndex referredSentenceIndex[i] = sentença referida pela sentença i (0-based)
     * @param saysTrue saysTrue[i] = true se i afirma "Sentence X is true", false caso "is false"
     */
    public static SentenceAnalysis analyzeSentences(int[] referredSentenceIndex, boolean[] saysTrue) {
        int n = referredSentenceIndex.length;
        if (saysTrue.length != n) {
            throw new IllegalArgumentException("Os vetores precisam ter o mesmo tamanho.");
        }

        List<List<ParityEdge>> graph = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int i = 0; i < n; i++) {
            int j = referredSentenceIndex[i];
            if (j < 0 || j >= n) {
                throw new IllegalArgumentException("Índice de sentença referida fora do intervalo.");
            }
            int parity = saysTrue[i] ? 0 : 1; // Si xor Sj = parity
            graph.get(i).add(new ParityEdge(j, parity));
            graph.get(j).add(new ParityEdge(i, parity));
        }

        int[] relativeToRoot = new int[n];
        Arrays.fill(relativeToRoot, -1);
        int maxTrue = 0;

        Deque<Integer> queue = new ArrayDeque<>();
        for (int start = 0; start < n; start++) {
            if (relativeToRoot[start] != -1) {
                continue;
            }
            relativeToRoot[start] = 0;
            int countParity0 = 0;
            int countParity1 = 0;
            queue.clear();
            queue.add(start);

            while (!queue.isEmpty()) {
                int u = queue.poll();
                if (relativeToRoot[u] == 0) {
                    countParity0++;
                } else {
                    countParity1++;
                }
                for (ParityEdge edge : graph.get(u)) {
                    int v = edge.to;
                    int expected = relativeToRoot[u] ^ edge.parity;
                    if (relativeToRoot[v] == -1) {
                        relativeToRoot[v] = expected;
                        queue.add(v);
                    } else if (relativeToRoot[v] != expected) {
                        return new SentenceAnalysis(false, 0);
                    }
                }
            }

            // Se raiz = 0, verdadeiros são os de paridade 1. Se raiz = 1, verdadeiros são os de paridade 0.
            maxTrue += Math.max(countParity0, countParity1);
        }

        return new SentenceAnalysis(true, maxTrue);
    }

    private record ParityEdge(int to, int parity) {}

    // =========================================================
    // Problem C - Will Indiana Jones Get There?
    // =========================================================

    public record WallSegment(double x1, double y1, double x2, double y2) {
        public static WallSegment fromInput(int x, int y, int l) {
            if (l >= 0) {
                return new WallSegment(x, y, x + l, y);
            }
            return new WallSegment(x, y, x, y + Math.abs(l));
        }
    }

    /**
     * Menor tamanho de tábua necessário para conectar a parede 0 à parede 1.
     */
    public static double minimumBoardLength(List<WallSegment> walls) {
        int n = walls.size();
        if (n < 2) {
            throw new IllegalArgumentException("É necessário pelo menos 2 segmentos.");
        }

        double[][] dist = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double d = segmentDistance(walls.get(i), walls.get(j));
                dist[i][j] = d;
                dist[j][i] = d;
            }
        }

        // Dijkstra minimax: custo do caminho = maior aresta no caminho.
        double[] best = new double[n];
        Arrays.fill(best, Double.POSITIVE_INFINITY);
        boolean[] used = new boolean[n];
        best[0] = 0.0;

        for (int step = 0; step < n; step++) {
            int u = -1;
            double minVal = Double.POSITIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                if (!used[i] && best[i] < minVal) {
                    minVal = best[i];
                    u = i;
                }
            }
            if (u == -1) {
                break;
            }
            if (u == 1) {
                return best[u];
            }
            used[u] = true;
            for (int v = 0; v < n; v++) {
                if (used[v] || u == v) {
                    continue;
                }
                double candidate = Math.max(best[u], dist[u][v]);
                if (candidate < best[v]) {
                    best[v] = candidate;
                }
            }
        }
        return best[1];
    }

    private static boolean isHorizontal(WallSegment s) {
        return almostEqual(s.y1, s.y2);
    }

    private static boolean rangesOverlap(double a1, double a2, double b1, double b2) {
        double l1 = Math.min(a1, a2);
        double r1 = Math.max(a1, a2);
        double l2 = Math.min(b1, b2);
        double r2 = Math.max(b1, b2);
        return Math.max(l1, l2) <= Math.min(r1, r2) + 1e-12;
    }

    private static boolean intersects(WallSegment a, WallSegment b) {
        boolean ah = isHorizontal(a);
        boolean bh = isHorizontal(b);

        if (ah && bh) {
            return almostEqual(a.y1, b.y1) && rangesOverlap(a.x1, a.x2, b.x1, b.x2);
        }
        if (!ah && !bh) {
            return almostEqual(a.x1, b.x1) && rangesOverlap(a.y1, a.y2, b.y1, b.y2);
        }
        WallSegment h = ah ? a : b;
        WallSegment v = ah ? b : a;

        double hx1 = Math.min(h.x1, h.x2);
        double hx2 = Math.max(h.x1, h.x2);
        double vy1 = Math.min(v.y1, v.y2);
        double vy2 = Math.max(v.y1, v.y2);

        return (v.x1 >= hx1 - 1e-12 && v.x1 <= hx2 + 1e-12)
            && (h.y1 >= vy1 - 1e-12 && h.y1 <= vy2 + 1e-12);
    }

    private static double segmentDistance(WallSegment a, WallSegment b) {
        if (intersects(a, b)) {
            return 0.0;
        }
        double d1 = pointToSegmentDistance(a.x1, a.y1, b);
        double d2 = pointToSegmentDistance(a.x2, a.y2, b);
        double d3 = pointToSegmentDistance(b.x1, b.y1, a);
        double d4 = pointToSegmentDistance(b.x2, b.y2, a);
        return Math.min(Math.min(d1, d2), Math.min(d3, d4));
    }

    private static double pointToSegmentDistance(double px, double py, WallSegment s) {
        double x1 = s.x1;
        double y1 = s.y1;
        double x2 = s.x2;
        double y2 = s.y2;
        double dx = x2 - x1;
        double dy = y2 - y1;
        double len2 = dx * dx + dy * dy;
        if (len2 == 0.0) {
            return Math.hypot(px - x1, py - y1);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / len2;
        t = Math.max(0.0, Math.min(1.0, t));
        double projX = x1 + t * dx;
        double projY = y1 + t * dy;
        return Math.hypot(px - projX, py - projY);
    }

    private static boolean almostEqual(double a, double b) {
        return Math.abs(a - b) <= 1e-12;
    }

    // =========================================================
    // Problem D - Duty Free Shop
    // =========================================================

    /**
     * Retorna índices 1-based das caixas que receberão Mindt.
     * Retorna null se for impossível.
     */
    public static int[] chooseMindtBoxes(int mindt, int lilka, int[] capacities) {
        int total = 0;
        for (int c : capacities) {
            total += c;
        }

        int lower = Math.max(0, total - lilka);
        int upper = mindt;
        if (lower > upper) {
            return null;
        }

        boolean[] dp = new boolean[mindt + 1];
        int[] prevSum = new int[mindt + 1];
        int[] prevBox = new int[mindt + 1];
        Arrays.fill(prevSum, -1);
        Arrays.fill(prevBox, -1);
        dp[0] = true;

        for (int i = 0; i < capacities.length; i++) {
            int c = capacities[i];
            for (int s = mindt; s >= c; s--) {
                if (!dp[s] && dp[s - c]) {
                    dp[s] = true;
                    prevSum[s] = s - c;
                    prevBox[s] = i + 1; // 1-based
                }
            }
        }

        int chosenSum = -1;
        for (int s = lower; s <= upper; s++) {
            if (dp[s] && total - s <= lilka) {
                chosenSum = s;
                break;
            }
        }
        if (chosenSum == -1) {
            return null;
        }

        List<Integer> chosenBoxes = new ArrayList<>();
        int s = chosenSum;
        while (s > 0) {
            int box = prevBox[s];
            if (box < 0) {
                throw new IllegalStateException("Reconstrução inválida do subconjunto.");
            }
            chosenBoxes.add(box);
            s = prevSum[s];
        }
        Collections.sort(chosenBoxes);
        int[] answer = new int[chosenBoxes.size()];
        for (int i = 0; i < chosenBoxes.size(); i++) {
            answer[i] = chosenBoxes.get(i);
        }
        return answer;
    }

    // =========================================================
    // Problem E - Not Too Convex Hull
    // =========================================================

    public record IntPoint(long x, long y) {}

    /**
     * Área mínima total para B "wrappings". pointsWithOrigin[0] deve ser a origem.
     */
    public static double minimumWrappingArea(int bands, IntPoint[] pointsWithOrigin) {
        if (bands < 1) {
            throw new IllegalArgumentException("Número de faixas inválido.");
        }
        if (pointsWithOrigin.length < 3) {
            throw new IllegalArgumentException("Quantidade de pontos inválida.");
        }

        IntPoint origin = pointsWithOrigin[0];
        int m = pointsWithOrigin.length - 1; // sem a origem
        if (m < 2 * bands) {
            throw new IllegalArgumentException("Instância inválida: faltam pontos para B polígonos.");
        }

        IntPoint[] sorted = new IntPoint[m];
        for (int i = 0; i < m; i++) {
            sorted[i] = pointsWithOrigin[i + 1];
        }
        Arrays.sort(sorted, angleComparator(origin));

        IntPoint[] doubled = new IntPoint[2 * m];
        for (int i = 0; i < m; i++) {
            doubled[i] = sorted[i];
            doubled[i + m] = sorted[i];
        }

        double[][] area = new double[2 * m][2 * m];
        for (int i = 0; i < 2 * m; i++) {
            int maxJ = Math.min(2 * m - 1, i + m - 1);
            for (int j = i; j <= maxJ; j++) {
                area[i][j] = wrappedAreaForInterval(origin, doubled, i, j);
            }
        }

        double answer = Double.POSITIVE_INFINITY;
        for (int start = 0; start < m; start++) {
            int end = start + m - 1;
            double candidate = solveLinearPartition(area, start, end, bands);
            answer = Math.min(answer, candidate);
        }
        return answer;
    }

    private static double solveLinearPartition(double[][] area, int start, int end, int bands) {
        double[][] dp = new double[end + 3][bands + 1];
        for (double[] row : dp) {
            Arrays.fill(row, Double.POSITIVE_INFINITY);
        }
        dp[end + 1][0] = 0.0;

        for (int pos = end; pos >= start; pos--) {
            int remainingPoints = end - pos + 1;
            for (int k = 1; k <= bands; k++) {
                if (remainingPoints < 2 * k) {
                    continue; // cada wrapping precisa de pelo menos 2 pontos + origem
                }
                int firstEnd = pos + 1;
                int lastEnd = end - 2 * (k - 1);
                for (int splitEnd = firstEnd; splitEnd <= lastEnd; splitEnd++) {
                    double tail = dp[splitEnd + 1][k - 1];
                    if (Double.isInfinite(tail)) {
                        continue;
                    }
                    double candidate = area[pos][splitEnd] + tail;
                    if (candidate < dp[pos][k]) {
                        dp[pos][k] = candidate;
                    }
                }
            }
        }
        return dp[start][bands];
    }

    private static Comparator<IntPoint> angleComparator(IntPoint origin) {
        return (a, b) -> {
            int ha = halfPlane(a, origin);
            int hb = halfPlane(b, origin);
            if (ha != hb) {
                return Integer.compare(ha, hb);
            }
            long cross = cross(origin, a, b);
            if (cross != 0) {
                return cross > 0 ? -1 : 1; // anti-horário
            }
            long da = squaredDistance(origin, a);
            long db = squaredDistance(origin, b);
            return Long.compare(da, db);
        };
    }

    private static int halfPlane(IntPoint p, IntPoint origin) {
        long dx = p.x - origin.x;
        long dy = p.y - origin.y;
        return (dy > 0 || (dy == 0 && dx >= 0)) ? 0 : 1;
    }

    private static long squaredDistance(IntPoint a, IntPoint b) {
        long dx = a.x - b.x;
        long dy = a.y - b.y;
        return dx * dx + dy * dy;
    }

    private static double wrappedAreaForInterval(IntPoint origin, IntPoint[] points, int left, int right) {
        List<IntPoint> subset = new ArrayList<>(right - left + 2);
        subset.add(origin);
        for (int i = left; i <= right; i++) {
            subset.add(points[i]);
        }
        List<IntPoint> hull = convexHull(subset);
        long area2 = polygonDoubleArea(hull);
        return Math.abs(area2) / 2.0;
    }

    private static List<IntPoint> convexHull(List<IntPoint> points) {
        List<IntPoint> sorted = new ArrayList<>(points);
        sorted.sort((p1, p2) -> {
            if (p1.x != p2.x) {
                return Long.compare(p1.x, p2.x);
            }
            return Long.compare(p1.y, p2.y);
        });

        if (sorted.size() <= 2) {
            return sorted;
        }

        List<IntPoint> lower = new ArrayList<>();
        for (IntPoint p : sorted) {
            while (lower.size() >= 2
                && cross(lower.get(lower.size() - 2), lower.get(lower.size() - 1), p) <= 0) {
                lower.remove(lower.size() - 1);
            }
            lower.add(p);
        }

        List<IntPoint> upper = new ArrayList<>();
        for (int i = sorted.size() - 1; i >= 0; i--) {
            IntPoint p = sorted.get(i);
            while (upper.size() >= 2
                && cross(upper.get(upper.size() - 2), upper.get(upper.size() - 1), p) <= 0) {
                upper.remove(upper.size() - 1);
            }
            upper.add(p);
        }

        lower.remove(lower.size() - 1);
        upper.remove(upper.size() - 1);
        lower.addAll(upper);
        return lower;
    }

    private static long polygonDoubleArea(List<IntPoint> polygon) {
        if (polygon.size() < 3) {
            return 0L;
        }
        long area2 = 0L;
        int n = polygon.size();
        for (int i = 0; i < n; i++) {
            IntPoint a = polygon.get(i);
            IntPoint b = polygon.get((i + 1) % n);
            area2 += a.x * b.y - a.y * b.x;
        }
        return area2;
    }

    private static long cross(IntPoint a, IntPoint b, IntPoint c) {
        long abx = b.x - a.x;
        long aby = b.y - a.y;
        long acx = c.x - a.x;
        long acy = c.y - a.y;
        return abx * acy - aby * acx;
    }

    // =========================================================
    // Problem F - I hate SPAM, but some people love it
    // =========================================================

    public record SpamMessage(int origin, int t1, int t2, String a1, String a2, String a3) {}

    /**
     * Devolve as linhas já no formato do output.
     *
     * @param friends adjacency list em 0-based
     * @param messages mensagens SPAM na ordem de entrada
     * @param names nomes das pessoas em 0-based
     */
    public static List<String> spamAttributes(int[][] friends, List<SpamMessage> messages, String[] names) {
        int n = friends.length;
        if (names.length != n) {
            throw new IllegalArgumentException("Quantidade de nomes difere da quantidade de pessoas.");
        }

        List<List<String>> attributesByPerson = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            attributesByPerson.add(new ArrayList<>());
        }

        int[] outDegree = new int[n];
        for (int i = 0; i < n; i++) {
            outDegree[i] = friends[i].length;
        }

        for (SpamMessage message : messages) {
            boolean[] reached = new boolean[n];
            Deque<Integer> stack = new ArrayDeque<>();
            stack.push(message.origin);
            reached[message.origin] = true;
            while (!stack.isEmpty()) {
                int u = stack.pop();
                for (int v : friends[u]) {
                    if (!reached[v]) {
                        reached[v] = true;
                        stack.push(v);
                    }
                }
            }

            for (int person = 0; person < n; person++) {
                int forwarded = reached[person] ? outDegree[person] : 0;
                String attribute;
                if (forwarded < message.t1) {
                    attribute = message.a1;
                } else if (forwarded < message.t2) {
                    attribute = message.a2;
                } else {
                    attribute = message.a3;
                }
                attributesByPerson.get(person).add(attribute);
            }
        }

        List<String> outputLines = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String attrs = String.join(" ", attributesByPerson.get(i));
            if (attrs.isEmpty()) {
                outputLines.add(names[i] + ":");
            } else {
                outputLines.add(names[i] + ": " + attrs);
            }
        }
        return outputLines;
    }

    // =========================================================
    // Problem G - Noise Effect
    // =========================================================

    /**
     * Percentual máximo de pixels compatíveis (|a-b| <= 100) considerando as 8 simetrias do quadrado.
     */
    public static double maximumConfidence(int[][] standard, int[][] scanned) {
        int n = standard.length;
        if (n == 0 || scanned.length != n) {
            throw new IllegalArgumentException("Matrizes inválidas.");
        }
        for (int i = 0; i < n; i++) {
            if (standard[i].length != n || scanned[i].length != n) {
                throw new IllegalArgumentException("As matrizes devem ser quadradas NxN.");
            }
        }

        int bestMatches = 0;
        int[][] rotated = deepCopy(scanned);
        for (int r = 0; r < 4; r++) {
            bestMatches = Math.max(bestMatches, countClosePixels(standard, rotated));
            int[][] mirrored = mirrorHorizontally(rotated);
            bestMatches = Math.max(bestMatches, countClosePixels(standard, mirrored));
            rotated = rotate90Clockwise(rotated);
        }

        return (100.0 * bestMatches) / (n * n);
    }

    private static int countClosePixels(int[][] standard, int[][] candidate) {
        int n = standard.length;
        int count = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (Math.abs(standard[i][j] - candidate[i][j]) <= 100) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int[][] deepCopy(int[][] matrix) {
        int[][] copy = new int[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            copy[i] = Arrays.copyOf(matrix[i], matrix[i].length);
        }
        return copy;
    }

    private static int[][] rotate90Clockwise(int[][] matrix) {
        int n = matrix.length;
        int[][] out = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                out[j][n - 1 - i] = matrix[i][j];
            }
        }
        return out;
    }

    private static int[][] mirrorHorizontally(int[][] matrix) {
        int n = matrix.length;
        int[][] out = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                out[i][n - 1 - j] = matrix[i][j];
            }
        }
        return out;
    }

    // =========================================================
    // Problem H - Supermarket
    // =========================================================

    /**
     * Retorna custo mínimo em centavos para comprar os itens em ordem.
     * Retorna -1 se for impossível.
     */
    public static long minimumShoppingCostCents(int[] shoppingList, int[] marketProductIds, long[] marketPricesCents) {
        int m = shoppingList.length;
        int n = marketProductIds.length;
        if (marketPricesCents.length != n) {
            throw new IllegalArgumentException("Vetores de mercado com tamanhos diferentes.");
        }

        long inf = Long.MAX_VALUE / 4;
        long[] prevPrefixMin = new long[n + 1];
        Arrays.fill(prevPrefixMin, 0L); // custo para comprar 0 itens

        for (int i = 1; i <= m; i++) {
            long[] curPrefixMin = new long[n + 1];
            Arrays.fill(curPrefixMin, inf);
            curPrefixMin[0] = inf;
            for (int j = 1; j <= n; j++) {
                long takeHere = inf;
                if (marketProductIds[j - 1] == shoppingList[i - 1] && prevPrefixMin[j - 1] < inf) {
                    takeHere = prevPrefixMin[j - 1] + marketPricesCents[j - 1];
                }
                curPrefixMin[j] = Math.min(curPrefixMin[j - 1], takeHere);
            }
            prevPrefixMin = curPrefixMin;
        }

        long answer = prevPrefixMin[n];
        return answer >= inf ? -1L : answer;
    }

    public static String formatMoneyFromCents(long cents) {
        if (cents < 0) {
            return "Impossible";
        }
        BigDecimal amount = BigDecimal.valueOf(cents, 2);
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
