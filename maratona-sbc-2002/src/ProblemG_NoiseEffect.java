import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * Problema G - Noise Effect (Maratona SBC / ICPC 2002).
 *
 * <p>Comparamos a imagem padrao de um token quadrado com a imagem lida pelo
 * scanner. Como o token quadrado pode ser inserido em varias posicoes (e ainda
 * pode ser virado de cabeca para baixo), testamos as 8 simetrias do quadrado: as
 * 4 rotacoes (0&deg;, 90&deg;, 180&deg;, 270&deg;) da imagem lida e as 4 rotacoes
 * de sua imagem espelhada. Ficamos com a de maior "grau de confianca", que e a
 * porcentagem de pixels cuja intensidade difere em 100 ou menos do pixel
 * correspondente da imagem padrao.
 *
 * <p>Complexidade: O(L&sup2;) por orientacao, isto e, O(L&sup2;) no total
 * (constante 8). Para L &le; 400, sao no maximo ~1,3 milhao de comparacoes por
 * caso de teste.
 */
public final class ProblemG_NoiseEffect {

    private ProblemG_NoiseEffect() {
    }

    private static final int TOLERANCE = 100;

    /**
     * Maior grau de confianca (em porcentagem) considerando as 8 orientacoes.
     *
     * @param standard imagem padrao L x L
     * @param scanned  imagem lida pelo scanner L x L
     * @return porcentagem de pixels compativeis na melhor orientacao
     */
    public static double bestConfidence(int[][] standard, int[][] scanned) {
        int size = standard.length;
        int totalPixels = size * size;

        int bestMatches = 0;
        // Testamos a imagem lida e sua versao espelhada; para cada uma, as 4 rotacoes.
        int[][][] startingImages = {scanned, mirror(scanned)};
        for (int[][] image : startingImages) {
            int[][] rotated = image;
            for (int rotation = 0; rotation < 4; rotation++) {
                bestMatches = Math.max(bestMatches, countMatches(standard, rotated));
                rotated = rotateClockwise(rotated);
            }
        }
        return 100.0 * bestMatches / totalPixels;
    }

    /** Conta os pixels em que as duas imagens diferem em no maximo TOLERANCE. */
    private static int countMatches(int[][] standard, int[][] image) {
        int matches = 0;
        for (int row = 0; row < standard.length; row++) {
            int[] standardRow = standard[row];
            int[] imageRow = image[row];
            for (int col = 0; col < standardRow.length; col++) {
                if (Math.abs(standardRow[col] - imageRow[col]) <= TOLERANCE) {
                    matches++;
                }
            }
        }
        return matches;
    }

    /** Rotaciona a matriz 90 graus no sentido horario. */
    private static int[][] rotateClockwise(int[][] image) {
        int size = image.length;
        int[][] result = new int[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                // pixel (row, col) vai para (col, size-1-row) na rotacao horaria.
                result[col][size - 1 - row] = image[row][col];
            }
        }
        return result;
    }

    /** Espelha a matriz horizontalmente (inverte as colunas). */
    private static int[][] mirror(int[][] image) {
        int size = image.length;
        int[][] result = new int[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                result[row][size - 1 - col] = image[row][col];
            }
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        FastReader in = new FastReader(System.in);
        StringBuilder out = new StringBuilder();
        while (true) {
            int size = in.nextInt();
            if (size == 0) {
                break;
            }
            int[][] standard = readImage(in, size);
            int[][] scanned = readImage(in, size);
            double confidence = bestConfidence(standard, scanned);
            out.append(String.format(Locale.US, "%.2f", confidence)).append('\n');
        }
        System.out.print(out);
    }

    private static int[][] readImage(FastReader in, int size) throws IOException {
        int[][] image = new int[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                image[row][col] = in.nextInt();
            }
        }
        return image;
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
