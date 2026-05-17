package maratona2011;

import java.util.List;

/**
 * Testes para as 9 solucoes da Maratona SBC 2011.
 *
 * Sem dependencia externa de JUnit: imprime resultados e usa
 * codigo de saida != 0 em caso de falha.
 *
 * Cada problema tem:
 *   - exemplo oficial (verificado contra gabarito do enunciado)
 *   - casos adicionais inventados, projetados para cobrir
 *     situacoes nao triviais.
 */
public class AllTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testA();
        testB();
        testC();
        testD();
        testE();
        testF();
        testG();
        testH();
        testI();
        System.out.println();
        System.out.println("Resultado: " + passed + " passou, " + failed + " falhou.");
        if (failed > 0) System.exit(1);
    }

    // --------------------- helpers ---------------------
    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("[OK] " + name); }
        else    { failed++; System.out.println("[FAIL] " + name); }
    }
    private static void checkEq(String name, Object expected, Object actual) {
        boolean ok = (expected == null && actual == null)
                || (expected != null && expected.equals(actual));
        if (ok) { passed++; System.out.println("[OK] " + name); }
        else { failed++; System.out.println("[FAIL] " + name
                + " | esperado=" + expected + " obtido=" + actual); }
    }
    private static void checkClose(String name, double expected, double actual, double eps) {
        boolean ok = Math.abs(expected - actual) <= eps;
        if (ok) { passed++; System.out.println("[OK] " + name + " (" + actual + ")"); }
        else { failed++; System.out.println("[FAIL] " + name
                + " | esperado=" + expected + " obtido=" + actual); }
    }

    // --------------------- A ---------------------
    private static void testA() {
        System.out.println("\n== Problema A: Acido Ribonucleico Alienigena ==");
        // Exemplos oficiais
        checkEq("A-oficial-1 SBC", 1, ProblemaA.maxLigacoes("SBC"));
        checkEq("A-oficial-2 FCC", 1, ProblemaA.maxLigacoes("FCC"));
        checkEq("A-oficial-3 SFBC", 0, ProblemaA.maxLigacoes("SFBC"));
        checkEq("A-oficial-4 SFBCFSCB", 4, ProblemaA.maxLigacoes("SFBCFSCB"));
        checkEq("A-oficial-5 CFCBSFFSBCCB", 5, ProblemaA.maxLigacoes("CFCBSFFSBCCB"));
        // Casos extras
        checkEq("A-uma base", 0, ProblemaA.maxLigacoes("B"));
        checkEq("A-par valido", 1, ProblemaA.maxLigacoes("BS"));
        checkEq("A-par invalido", 0, ProblemaA.maxLigacoes("BC"));
        checkEq("A-dobra palindromo grande", 4, ProblemaA.maxLigacoes("BSBSBSBS"));
        // BSBSBSBS dobrando inteiramente: B-S, S-B, B-S, S-B = 4 pares
        // OK, alternativa: 4 dobras pequenas BS = 4 ligacoes. Mesmo total.
        checkEq("A-string sem matchs", 0, ProblemaA.maxLigacoes("BBBBCCCC"));
        // BBBBCCCC: nao ha pares B-S nem C-F adjacentes; dobras
        // simetricas como BBBB ou CCCC tambem nao tem pares validos.
        checkEq("A-string mix", 5, ProblemaA.maxLigacoes("BSBSCFCFBS"));
        // Dobras [0,1] BS, [2,3] BS, [4,5] CF, [6,7] CF, [8,9] BS -> 5
        checkEq("A-impar sem dobra util", 0, ProblemaA.maxLigacoes("SFB"));
    }

    // --------------------- B ---------------------
    private static void testB() {
        System.out.println("\n== Problema B: Botas perdidas ==");
        int[] t1 = {40, 41, 41, 40};
        char[] l1 = {'D', 'E', 'D', 'E'};
        checkEq("B-oficial-1", 2, ProblemaB.contarPares(t1, l1));

        int[] t2 = {38, 39, 40, 38, 40, 37};
        char[] l2 = {'E', 'E', 'D', 'D', 'D', 'E'};
        checkEq("B-oficial-2", 1, ProblemaB.contarPares(t2, l2));

        // Casos extras
        checkEq("B-todas direitas",
                0, ProblemaB.contarPares(new int[]{40, 40, 40, 40}, new char[]{'D','D','D','D'}));
        checkEq("B-empate sizes",
                3, ProblemaB.contarPares(new int[]{40,40,40,40,40,40}, new char[]{'D','D','D','E','E','E'}));
        checkEq("B-vazio", 0, ProblemaB.contarPares(new int[]{}, new char[]{}));
        checkEq("B-min size", 1, ProblemaB.contarPares(new int[]{30,30}, new char[]{'D','E'}));
        checkEq("B-max size", 1, ProblemaB.contarPares(new int[]{60,60}, new char[]{'D','E'}));
    }

    // --------------------- C ---------------------
    private static void testC() {
        System.out.println("\n== Problema C: Campeonato de SMS ==");
        // Exemplos oficiais
        checkClose("C-oficial gol",    1.43,  ProblemaC.tempoMinimo("gol"),                0.005);
        checkClose("C-oficial ogro",   2.03,  ProblemaC.tempoMinimo("ogro"),               0.005);
        checkClose("C-oficial casa",   2.19,  ProblemaC.tempoMinimo("casa"),               0.005);
        checkClose("C-oficial garra",  2.23,  ProblemaC.tempoMinimo("garra"),              0.005);
        checkClose("C-oficial paraq",  10.10, ProblemaC.tempoMinimo("paraquedas com defeito"), 0.005);

        // Caso extra: uma letra "g" -> tecla 4 (esquerdo ja esta), 1 pressao = 0.20s
        checkClose("C-g sozinho", 0.20, ProblemaC.tempoMinimo("g"), 1e-9);
        // "m" -> tecla 6 (direito ja esta), 1 pressao = 0.20s
        checkClose("C-m sozinho", 0.20, ProblemaC.tempoMinimo("m"), 1e-9);
        // "gm" -> tecla 4 (esq) + tecla 6 (dir): 0.20 + 0.20 = 0.40 (independentes)
        checkClose("C-gm", 0.40, ProblemaC.tempoMinimo("gm"), 1e-9);
    }

    // --------------------- D ---------------------
    private static void testD() {
        System.out.println("\n== Problema D: Desvio de rua ==");
        // Exemplos oficiais
        int[][] caso1 = {{1,2,2},{2,3,2},{3,1,2}};
        checkEq("D-oficial-1", '-', ProblemaD.resolver(3, caso1));
        int[][] caso2 = {{1,2,1},{2,3,1},{3,1,1}};
        checkEq("D-oficial-2", '2', ProblemaD.resolver(3, caso2));
        int[][] caso3 = {{1,2,2}};
        checkEq("D-oficial-3", '*', ProblemaD.resolver(2, caso3));
        int[][] caso4 = {{3,4,1},{1,3,2},{2,4,2},{3,5,2},{2,1,1},{4,1,1}};
        checkEq("D-oficial-4", '1', ProblemaD.resolver(5, caso4));

        // Extras
        int[][] sozinho = {{1,2,2},{2,1,1}};
        // Apos remover 1-2 dupla resta 2->1 unica. Subjacente conexo,
        // mas 1 nao alcanca 2 -> apenas inverter unicas tambem nao
        // resolve pois temos 1 aresta unica e basta orientar como
        // queremos? Robbins: multigrafo nao-direcionado com 1 aresta
        // entre 1-2 -> ponte -> resposta '2'.
        checkEq("D-extra-2nos-unica-extra", '2', ProblemaD.resolver(2, sozinho));

        // Duas duplas paralelas
        int[][] duplas = {{1,2,2},{1,2,2}};
        // remove 1a, sobra 1-2 dupla -> forte conexo -> '-'
        checkEq("D-duplas-paralelas", '-', ProblemaD.resolver(2, duplas));

        // Ciclo de unicas
        int[][] cic = {{1,2,1},{2,3,1},{3,4,1},{4,1,1}};
        // remove 1->2, sobra 2->3, 3->4, 4->1. Subjacente conexo.
        // Forte? De 1: nada. Nao. SCCs: {1},{2},{3},{4}.
        // Condensacao: 2->3->4->1. Subjacente eh um caminho -> tem pontes -> '2'.
        checkEq("D-ciclo-unicas", '2', ProblemaD.resolver(4, cic));
    }

    // --------------------- E ---------------------
    private static void testE() {
        System.out.println("\n== Problema E: Estacionamento ==");
        ProblemaE.Evento[] e1 = {
                ProblemaE.Evento.chegada(1234, 5),
                ProblemaE.Evento.chegada(1111, 4),
                ProblemaE.Evento.chegada(2222, 4),
                ProblemaE.Evento.chegada(4321, 3),
                ProblemaE.Evento.saida(1111),
                ProblemaE.Evento.chegada(2002, 6),
                ProblemaE.Evento.chegada(4321, 3),
        };
        checkEq("E-oficial-1", 30, ProblemaE.faturamento(10, e1));

        ProblemaE.Evento[] e2 = {
                ProblemaE.Evento.chegada(1000, 10),
                ProblemaE.Evento.chegada(1001, 10),
                ProblemaE.Evento.chegada(1002, 10),
                ProblemaE.Evento.saida(1000),
                ProblemaE.Evento.saida(1002),
                ProblemaE.Evento.chegada(1003, 20),
                ProblemaE.Evento.saida(1001),
                ProblemaE.Evento.chegada(1004, 20),
                ProblemaE.Evento.saida(1004),
                ProblemaE.Evento.chegada(1005, 30),
        };
        checkEq("E-oficial-2", 50, ProblemaE.faturamento(30, e2));

        ProblemaE.Evento[] e3 = {
                ProblemaE.Evento.chegada(1234, 20),
                ProblemaE.Evento.chegada(5678, 1),
                ProblemaE.Evento.saida(1234),
                ProblemaE.Evento.chegada(1234, 20),
                ProblemaE.Evento.chegada(5678, 1),
                ProblemaE.Evento.saida(1234),
                ProblemaE.Evento.chegada(5678, 1),
                ProblemaE.Evento.chegada(1234, 20),
                ProblemaE.Evento.chegada(5555, 1),
                ProblemaE.Evento.saida(5678),
        };
        checkEq("E-oficial-3", 40, ProblemaE.faturamento(20, e3));

        // Extras
        // Veiculo maior que estacionamento -> nao entra
        ProblemaE.Evento[] ex1 = { ProblemaE.Evento.chegada(1000, 11) };
        checkEq("E-extra-maior-que-pista", 0, ProblemaE.faturamento(10, ex1));

        // Lotacao perfeita
        ProblemaE.Evento[] ex2 = {
                ProblemaE.Evento.chegada(1000, 3),
                ProblemaE.Evento.chegada(1001, 3),
                ProblemaE.Evento.chegada(1002, 3),
                ProblemaE.Evento.chegada(1003, 1),
        };
        checkEq("E-extra-lotacao-perfeita", 40, ProblemaE.faturamento(10, ex2));
    }

    // --------------------- F ---------------------
    private static void testF() {
        System.out.println("\n== Problema F: Foco ==");
        checkEq("F-oficial-1", 2, ProblemaF.minimoFotos(
                new int[]{1,2,4}, new int[]{3,5,6}));
        checkEq("F-oficial-2", 3, ProblemaF.minimoFotos(
                new int[]{1,5,3,5,1}, new int[]{2,6,4,6,2}));
        // Extras
        checkEq("F-todos iguais", 1, ProblemaF.minimoFotos(
                new int[]{5,5,5}, new int[]{10,10,10}));
        // Intervalos disjuntos
        checkEq("F-disjuntos", 4, ProblemaF.minimoFotos(
                new int[]{1,3,5,7}, new int[]{2,4,6,8}));
        // Um so intervalo
        checkEq("F-um", 1, ProblemaF.minimoFotos(new int[]{1}, new int[]{1_000_000_000}));
    }

    // --------------------- G ---------------------
    private static void testG() {
        System.out.println("\n== Problema G: Guarda Costeira ==");
        checkEq("G-oficial-1", 'S', ProblemaG.alcanca(5, 1, 12));
        checkEq("G-oficial-2", 'N', ProblemaG.alcanca(12, 10, 7));
        checkEq("G-oficial-3", 'N', ProblemaG.alcanca(12, 9, 10));
        checkEq("G-oficial-4", 'N', ProblemaG.alcanca(10, 5, 5));
        checkEq("G-oficial-5", 'S', ProblemaG.alcanca(9, 12, 15));
        // Extras
        checkEq("G-extra-fugitivo-rapido", 'N', ProblemaG.alcanca(1, 100, 1));
        checkEq("G-extra-igualdade-trivial", 'S', ProblemaG.alcanca(1, 1, 2));
    }

    // --------------------- H ---------------------
    private static void testH() {
        System.out.println("\n== Problema H: Homem, Elefante e Rato ==");
        // Caso oficial 1
        int[][] ops1 = {
                {1, 1, 10},      // C 1 10 -> 10 0 0
                {0, 5, 6},       // M 5 6
                {1, 5, 6},       // C 5 6 -> 0 2 0
                {0, 6, 7},       // M 6 7
                {1, 4, 8},       // C 4 8 -> 2 2 1
                {0, 1, 10},      // M 1 10
                {1, 1, 10},      // C 1 10 -> 1 7 2
        };
        List<int[]> r1 = ProblemaH.processar(10, ops1);
        check("H-oficial-1.1", java.util.Arrays.equals(new int[]{10,0,0}, r1.get(0)));
        check("H-oficial-1.2", java.util.Arrays.equals(new int[]{0,2,0}, r1.get(1)));
        check("H-oficial-1.3", java.util.Arrays.equals(new int[]{2,2,1}, r1.get(2)));
        check("H-oficial-1.4", java.util.Arrays.equals(new int[]{1,7,2}, r1.get(3)));

        // Caso oficial 2
        int[][] ops2 = {
                {0, 1, 5},
                {0, 2, 4},
                {0, 1, 2},
                {0, 4, 5},
                {1, 1, 5}, // C 1 5 -> 2 0 3
                {1, 3, 4}, // C 3 4 -> 1 0 1
        };
        List<int[]> r2 = ProblemaH.processar(5, ops2);
        check("H-oficial-2.1", java.util.Arrays.equals(new int[]{2,0,3}, r2.get(0)));
        check("H-oficial-2.2", java.util.Arrays.equals(new int[]{1,0,1}, r2.get(1)));

        // Extra: 3 mudancas voltam ao inicio
        int[][] ops3 = {
                {0,1,5},{0,1,5},{0,1,5},
                {1,1,5}
        };
        List<int[]> r3 = ProblemaH.processar(5, ops3);
        check("H-extra-3-shifts", java.util.Arrays.equals(new int[]{5,0,0}, r3.get(0)));

        // Extra: 1 jogador, varias mudancas
        int[][] ops4 = {
                {0,1,1},{0,1,1},
                {1,1,1}
        };
        List<int[]> r4 = ProblemaH.processar(1, ops4);
        check("H-extra-1jogador", java.util.Arrays.equals(new int[]{0,0,1}, r4.get(0)));
    }

    // --------------------- I ---------------------
    private static void testI() {
        System.out.println("\n== Problema I: Incidente em Atlantida ==");

        // Exemplo oficial 1
        int[][] p1 = {{5,-4,5,4}};
        int[][] c1 = {{1,0},{5,5},{9,0}};
        checkClose("I-oficial-1", 8.1, ProblemaI.resolver(1, p1, c1, 0,0,10,0), 0.05);

        // Exemplo oficial 2
        int[][] p2 = {{10,-10,10,10}};
        int[][] c2 = {{1,0},{5,0},{9,0}};
        checkClose("I-oficial-2", 21.1, ProblemaI.resolver(1, p2, c2, 0,0,11,0), 0.05);

        // Exemplo oficial 3
        int[][] p3 = {{5,0,5,5}};
        int[][] c3 = {{1,0},{9,0}};
        checkClose("I-oficial-3", 10.0, ProblemaI.resolver(1, p3, c3, 0,0,10,0), 0.05);

        // Extra: sem paredes e sem cabines, caminho direto
        checkClose("I-extra-direto", 5.0, ProblemaI.resolver(
                0, new int[0][], new int[0][], 0,0,3,4), 1e-6);

        // Extra: sem teletransporte, com parede que bloqueia, contornar
        int[][] p4 = {{5,-1,5,1}};
        checkClose("I-extra-contorna-sem-tp",
                Math.hypot(5,1) + Math.hypot(5,1),
                ProblemaI.resolver(0, p4, new int[0][], 0,0,10,0), 1e-6);
    }
}
