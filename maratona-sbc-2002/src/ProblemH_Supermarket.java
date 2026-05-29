import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Problema H - Supermarket (Maratona SBC / ICPC South America 2002).
 *
 * <p>O senhor Jones percorre os corredores UMA unica vez, da esquerda para a
 * direita, e precisa comprar os produtos exatamente na ordem da lista da
 * esposa. Comprar o item j na posicao i do corredor obriga o item j+1 a ser
 * comprado em uma posicao posterior a i. Queremos o custo minimo total.
 *
 * <p>Isto e, no fundo, encontrar uma subsequencia (indices crescentes no
 * corredor) cujos identificadores casem, em ordem, com a lista de compras, e
 * que minimize a soma dos precos. A solucao de melhor desempenho e uma
 * programacao dinamica de uma dimensao varrida na ordem do corredor.
 */
public final class ProblemH_Supermarket {

    private ProblemH_Supermarket() {
    }

    /** Valor sentinela para "ainda inalcancavel" no vetor de DP. */
    private static final long INFINITY = Long.MAX_VALUE / 4;

    /**
     * Resolve uma sessao de compras.
     *
     * @param shoppingList identificadores dos produtos na ordem da lista da esposa (tamanho M)
     * @param aisleIds     identificadores dos produtos na ordem do corredor (tamanho N)
     * @param aislePrices  preco (em centavos) de cada produto do corredor, alinhado a aisleIds
     * @return custo minimo em centavos, ou {@code null} se for impossivel comprar tudo
     */
    public static Long minimumCost(int[] shoppingList, int[] aisleIds, long[] aislePrices) {
        int listSize = shoppingList.length;

        // Para cada identificador da lista, guardamos em quais posicoes j ele aparece.
        // Assim, ao olhar um produto do corredor, atualizamos apenas as posicoes uteis.
        Map<Integer, List<Integer>> positionsByProduct = indexShoppingListPositions(shoppingList);

        // best[j] = menor custo para ja ter comprado, em ordem, os j primeiros itens da lista.
        long[] best = new long[listSize + 1];
        java.util.Arrays.fill(best, INFINITY);
        best[0] = 0; // comprar zero itens custa zero.

        for (int product = 0; product < aisleIds.length; product++) {
            List<Integer> targetPositions = positionsByProduct.get(aisleIds[product]);
            if (targetPositions == null) {
                continue; // produto que nao esta na lista de compras: ignorado.
            }
            relaxPositionsForProduct(best, targetPositions, aislePrices[product]);
        }

        return best[listSize] >= INFINITY ? null : best[listSize];
    }

    private static Map<Integer, List<Integer>> indexShoppingListPositions(int[] shoppingList) {
        Map<Integer, List<Integer>> positionsByProduct = new HashMap<>();
        for (int j = 0; j < shoppingList.length; j++) {
            positionsByProduct
                    .computeIfAbsent(shoppingList[j], key -> new ArrayList<>())
                    .add(j + 1); // posicoes 1..M para casar com o indice de best.
        }
        return positionsByProduct;
    }

    /**
     * Tenta usar o produto corrente (preco {@code price}) para fechar cada posicao
     * da lista em que ele aparece.
     *
     * <p>Percorremos as posicoes em ordem DECRESCENTE para garantir que o mesmo
     * produto fisico nao seja usado para dois itens consecutivos da lista no mesmo
     * passo (best[j] le best[j-1] do estado anterior a este produto).
     */
    private static void relaxPositionsForProduct(long[] best, List<Integer> positions, long price) {
        for (int idx = positions.size() - 1; idx >= 0; idx--) {
            int j = positions.get(idx);
            if (best[j - 1] < INFINITY) {
                best[j] = Math.min(best[j], best[j - 1] + price);
            }
        }
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        FastReader in = new FastReader(System.in);
        StringBuilder out = new StringBuilder();
        while (true) {
            int m = in.nextInt();
            int n = in.nextInt();
            if (m == 0 && n == 0) {
                break;
            }
            int[] shoppingList = new int[m];
            for (int i = 0; i < m; i++) {
                shoppingList[i] = in.nextInt();
            }
            int[] aisleIds = new int[n];
            long[] aislePrices = new long[n];
            for (int i = 0; i < n; i++) {
                aisleIds[i] = in.nextInt();
                aislePrices[i] = in.nextCents();
            }
            Long cost = minimumCost(shoppingList, aisleIds, aislePrices);
            if (cost == null) {
                out.append("Impossible").append('\n');
            } else {
                out.append(String.format(Locale.US, "%.2f", cost / 100.0)).append('\n');
            }
        }
        System.out.print(out);
    }

    /** Leitor rapido de inteiros e de precos decimais convertidos para centavos. */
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
            int b = readNonSpace();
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

        /** Le um numero decimal (ex.: "0.29", "1.0", "10") e devolve em centavos. */
        long nextCents() throws IOException {
            int b = readNonSpace();
            boolean negative = b == '-';
            if (negative) {
                b = read();
            }
            long integerPart = 0;
            while (b >= '0' && b <= '9') {
                integerPart = integerPart * 10 + (b - '0');
                b = read();
            }
            long cents = integerPart * 100;
            if (b == '.') {
                b = read();
                int decimalDigits = 0;
                long fraction = 0;
                while (b >= '0' && b <= '9') {
                    if (decimalDigits < 2) {
                        fraction = fraction * 10 + (b - '0');
                        decimalDigits++;
                    }
                    b = read();
                }
                while (decimalDigits < 2) { // "1.0" -> 10 -> 100 centavos
                    fraction *= 10;
                    decimalDigits++;
                }
                cents += fraction;
            }
            return negative ? -cents : cents;
        }

        private int readNonSpace() throws IOException {
            int b = read();
            while (b == ' ' || b == '\n' || b == '\r' || b == '\t') {
                b = read();
            }
            return b;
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
