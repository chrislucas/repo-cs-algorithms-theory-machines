package maratona2011;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Problema E - Estacionamento (Maratona SBC 2011)
 *
 * Estacionamento em fila unica de comprimento C. Veiculos chegam
 * (placa P, comprimento Q) e o atendente procura o primeiro espaco
 * vago com comprimento >= Q a partir do inicio. Se achar, estaciona
 * (no inicio do espaco) e cobra R$10. Saem por placa.
 *
 * Algoritmo: TreeMap<Integer,Integer> mapeando inicio -> fim (exclusivo)
 *   de cada veiculo estacionado, ordenado por posicao. HashMap auxiliar
 *   placa -> inicio.
 *
 *   Chegada: itera pelos veiculos em ordem, calculando o tamanho
 *     do espaco antes de cada um (e o final). Custo O(K) por chegada
 *     onde K = numero de veiculos estacionados (<= N).
 *   Saida: O(log N) via HashMap + TreeMap.remove.
 *
 * Como C <= 1000 e N <= 10000, o pior caso eh O(N^2) = 10^8, mas em
 * geral muito menor. Em Java, com TreeMap, passa folgado.
 *
 * Alternativa de complexidade similar: lista encadeada de "blocos"
 * (livres e ocupados) com nodos diretamente acessiveis por placa.
 *
 * Alternativa O((N+C) log N): segment tree em [0,C) com max-prefixo
 * para encontrar o primeiro indice livre com gap >= Q.
 */
public final class ProblemaE {

    private ProblemaE() {}

    public enum Tipo { CHEGADA, SAIDA }

    public static final class Evento {
        public final Tipo tipo;
        public final int placa;
        public final int comprimento; // valido para CHEGADA
        public Evento(Tipo t, int placa, int comp) {
            this.tipo = t; this.placa = placa; this.comprimento = comp;
        }
        public static Evento chegada(int placa, int q) {
            return new Evento(Tipo.CHEGADA, placa, q);
        }
        public static Evento saida(int placa) {
            return new Evento(Tipo.SAIDA, placa, 0);
        }
    }

    /**
     * @param c comprimento do estacionamento
     * @param eventos eventos cronologicos
     * @return faturamento total (R$)
     */
    public static int faturamento(int c, Evento[] eventos) {
        TreeMap<Integer, Integer> ocupado = new TreeMap<>(); // inicio -> fim (exclusivo)
        Map<Integer, Integer> placaInicio = new HashMap<>();
        int faturamento = 0;

        for (Evento e : eventos) {
            if (e.tipo == Tipo.CHEGADA) {
                Integer pos = encontrarVaga(c, ocupado, e.comprimento);
                if (pos != null) {
                    ocupado.put(pos, pos + e.comprimento);
                    placaInicio.put(e.placa, pos);
                    faturamento += 10;
                }
            } else {
                Integer inicio = placaInicio.remove(e.placa);
                if (inicio != null) ocupado.remove(inicio);
            }
        }
        return faturamento;
    }

    /**
     * Encontra a posicao inicial do primeiro espaco vago de tamanho >= q.
     * Retorna null se nao houver.
     */
    private static Integer encontrarVaga(int c, TreeMap<Integer, Integer> ocupado, int q) {
        int prevEnd = 0;
        for (Map.Entry<Integer, Integer> en : ocupado.entrySet()) {
            int inicio = en.getKey();
            int gap = inicio - prevEnd;
            if (gap >= q) return prevEnd;
            prevEnd = en.getValue();
        }
        int gapFinal = c - prevEnd;
        if (gapFinal >= q) return prevEnd;
        return null;
    }
}
