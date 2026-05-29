import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Problema F - I hate SPAM, but some people love it (Maratona SBC / ICPC 2002).
 *
 * <p>Todos amam SPAM: ao receber uma mensagem pela primeira vez, a pessoa a
 * encaminha para TODOS os seus amigos (nunca encaminha a mesma mensagem duas
 * vezes). Cada pessoa adquire um atributo para CADA SPAM; o que muda e o numero
 * T de mensagens que ela encaminhou para aquele SPAM:
 * <ul>
 *   <li>se a pessoa e alcancada a partir do originador P (recebe a mensagem),
 *       ela a repassa a todos os amigos, logo T = grau de saida dela;</li>
 *   <li>se nunca recebe a mensagem, ela nada encaminha, logo T = 0.</li>
 * </ul>
 * O atributo vem da faixa em que T cai: T &lt; T1, T1 &le; T &lt; T2, ou T &ge; T2.
 *
 * <p>Complexidade por SPAM: O(N + arestas) para a busca em largura. Com no
 * maximo 100 SPAMs e N &le; 20, e praticamente instantaneo.
 */
public final class ProblemF_Spam {

    private ProblemF_Spam() {
    }

    /** Descricao de uma mensagem de SPAM. */
    public static final class Spam {
        final int originator; // pessoa que inicia (1-indexada)
        final int threshold1;
        final int threshold2;
        final String attributeLow;    // T < T1
        final String attributeMid;    // T1 <= T < T2
        final String attributeHigh;   // T >= T2

        public Spam(int originator, int threshold1, int threshold2,
                    String attributeLow, String attributeMid, String attributeHigh) {
            this.originator = originator;
            this.threshold1 = threshold1;
            this.threshold2 = threshold2;
            this.attributeLow = attributeLow;
            this.attributeMid = attributeMid;
            this.attributeHigh = attributeHigh;
        }
    }

    /**
     * Calcula os atributos adquiridos por cada pessoa.
     *
     * @param personCount numero de pessoas (1..personCount)
     * @param friends     lista de adjacencia 1-indexada: friends.get(i) sao os amigos de i
     * @param spams       mensagens de SPAM, na ordem em que aparecem
     * @return lista 1-indexada (indice 0 vazio); cada posicao contem, em ordem,
     *         um atributo por SPAM adquirido por aquela pessoa
     */
    public static List<List<String>> acquiredAttributes(int personCount,
                                                         List<List<Integer>> friends,
                                                         List<Spam> spams) {
        List<List<String>> attributesByPerson = new ArrayList<>();
        for (int i = 0; i <= personCount; i++) {
            attributesByPerson.add(new ArrayList<>());
        }

        for (Spam spam : spams) {
            boolean[] reached = reachableFrom(spam.originator, personCount, friends);
            for (int person = 1; person <= personCount; person++) {
                // Quem recebe a mensagem a repassa a todos os amigos (T = grau de saida);
                // quem nao recebe nada encaminha (T = 0). Todos ganham um atributo.
                int forwarded = reached[person] ? friends.get(person).size() : 0;
                attributesByPerson.get(person).add(classify(forwarded, spam));
            }
        }
        return attributesByPerson;
    }

    /** Busca em largura para descobrir quem recebe (e portanto encaminha) o SPAM. */
    private static boolean[] reachableFrom(int start, int personCount, List<List<Integer>> friends) {
        boolean[] reached = new boolean[personCount + 1];
        Deque<Integer> queue = new ArrayDeque<>();
        reached[start] = true;
        queue.add(start);
        while (!queue.isEmpty()) {
            int current = queue.poll();
            for (int friend : friends.get(current)) {
                if (!reached[friend]) {
                    reached[friend] = true;
                    queue.add(friend);
                }
            }
        }
        return reached;
    }

    /** Seleciona o atributo segundo a quantidade de mensagens encaminhadas. */
    private static String classify(int forwarded, Spam spam) {
        if (forwarded < spam.threshold1) {
            return spam.attributeLow;
        }
        if (forwarded < spam.threshold2) {
            return spam.attributeMid;
        }
        return spam.attributeHigh;
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder out = new StringBuilder();
        String line;
        while ((line = nextNonEmpty(reader)) != null) {
            int n = Integer.parseInt(line.trim());
            if (n == 0) {
                break;
            }
            List<List<Integer>> friends = readFriends(reader, n);
            List<Spam> spams = readSpams(reader);
            String[] names = new String[n + 1];
            for (int i = 1; i <= n; i++) {
                names[i] = nextNonEmpty(reader).trim();
            }
            List<List<String>> attributes = acquiredAttributes(n, friends, spams);
            for (int i = 1; i <= n; i++) {
                out.append(names[i]).append(": ");
                for (String attribute : attributes.get(i)) {
                    out.append(attribute).append(' ');
                }
                out.append('\n');
            }
        }
        System.out.print(out);
    }

    private static List<List<Integer>> readFriends(BufferedReader reader, int n) throws IOException {
        List<List<Integer>> friends = new ArrayList<>();
        friends.add(new ArrayList<>()); // posicao 0 nao usada
        for (int i = 1; i <= n; i++) {
            List<Integer> list = new ArrayList<>();
            StringTokenizer tokenizer = new StringTokenizer(nextNonEmpty(reader));
            while (tokenizer.hasMoreTokens()) {
                int value = Integer.parseInt(tokenizer.nextToken());
                if (value == 0) {
                    break;
                }
                list.add(value);
            }
            friends.add(list);
        }
        return friends;
    }

    private static List<Spam> readSpams(BufferedReader reader) throws IOException {
        List<Spam> spams = new ArrayList<>();
        while (true) {
            StringTokenizer tokenizer = new StringTokenizer(nextNonEmpty(reader));
            int originator = Integer.parseInt(tokenizer.nextToken());
            if (originator == 0) {
                break;
            }
            int t1 = Integer.parseInt(tokenizer.nextToken());
            int t2 = Integer.parseInt(tokenizer.nextToken());
            String a1 = tokenizer.nextToken();
            String a2 = tokenizer.nextToken();
            String a3 = tokenizer.nextToken();
            spams.add(new Spam(originator, t1, t2, a1, a2, a3));
        }
        return spams;
    }

    private static String nextNonEmpty(BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                return line;
            }
        }
        return null;
    }
}
