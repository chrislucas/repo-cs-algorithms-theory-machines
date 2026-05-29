package sbc2002;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Sbc2002FinalAlgorithmsTest {

    private Sbc2002FinalAlgorithmsTest() {}

    public static void main(String[] args) {
        testProblemA();
        testProblemB();
        testProblemC();
        testProblemD();
        testProblemE();
        testProblemF();
        testProblemG();
        testProblemH();
        System.out.println("Todos os testes passaram.");
    }

    private static void testProblemA() {
        String[] case1 = {
            "G Y Y",
            "G Y Y",
            "G Y Y",
            "W W W Y R R M M M G G B",
            "W W W Y R R M M M G G B",
            "W W W Y R R M M M G G B",
            "R B B",
            "R B B",
            "R B B"
        };
        String[] case2 = {
            "G Y Y",
            "G Y Y",
            "G Y Y",
            "W W W Y R R M M M G G B",
            "W M W Y R R M W M G G B",
            "W W W Y R R M M M G G B",
            "R B B",
            "R B B",
            "R B B"
        };
        String[] case3 = {
            "M W M",
            "W W G",
            "W W Y",
            "G Y Y M M B M B G W R B",
            "B Y Y M M B M G G W R R",
            "Y M G W B B R R G R R W",
            "R Y Y",
            "G B Y",
            "R G B"
        };
        assertTrue(Sbc2002FinalAlgorithms.grandpaRubikWins(case1, new int[] {-1}));
        assertFalse(Sbc2002FinalAlgorithms.grandpaRubikWins(case2, new int[] {-1}));
        assertTrue(Sbc2002FinalAlgorithms.grandpaRubikWins(case3, new int[] {4, 6, -2, 3, -4, 2, -3, -6}));

        String[] alreadySolved = {
            "Y Y Y",
            "Y Y Y",
            "Y Y Y",
            "W W W R R R M M M G G G",
            "W W W R R R M M M G G G",
            "W W W R R R M M M G G G",
            "B B B",
            "B B B",
            "B B B"
        };
        assertTrue(Sbc2002FinalAlgorithms.grandpaRubikWins(alreadySolved, new int[] {1, -1, 5, -5}));
    }

    private static void testProblemB() {
        Sbc2002FinalAlgorithms.SentenceAnalysis a1 = Sbc2002FinalAlgorithms.analyzeSentences(
            new int[] {0},
            new boolean[] {false}
        );
        assertFalse(a1.consistent());

        Sbc2002FinalAlgorithms.SentenceAnalysis a2 = Sbc2002FinalAlgorithms.analyzeSentences(
            new int[] {0},
            new boolean[] {true}
        );
        assertTrue(a2.consistent());
        assertEquals(1, a2.maxTrueSentences());

        Sbc2002FinalAlgorithms.SentenceAnalysis a3 = Sbc2002FinalAlgorithms.analyzeSentences(
            new int[] {1, 0, 2, 2, 3},
            new boolean[] {false, false, true, true, false}
        );
        assertTrue(a3.consistent());
        assertEquals(3, a3.maxTrueSentences());

        // Caso extra: duas componentes independentes com escolha por maioria.
        Sbc2002FinalAlgorithms.SentenceAnalysis extra = Sbc2002FinalAlgorithms.analyzeSentences(
            new int[] {1, 0, 3, 2},
            new boolean[] {true, true, false, false}
        );
        assertTrue(extra.consistent());
        assertEquals(3, extra.maxTrueSentences());
    }

    private static void testProblemC() {
        List<Sbc2002FinalAlgorithms.WallSegment> case1 = fromTriples(
            new int[][] {
                {1, 1, 5},
                {6, 8, 2},
                {7, 2, -2},
                {5, 3, 3},
                {2, 5, 2},
                {2, 3, 2},
                {2, 3, -2},
                {4, 3, -2},
                {0, 7, 1},
                {1, 8, 2},
                {3, 6, -2},
                {4, 7, 2},
                {6, 6, 1},
                {6, 6, -2}
            }
        );
        List<Sbc2002FinalAlgorithms.WallSegment> case2 = fromTriples(
            new int[][] {
                {-10, 0, 20},
                {-5, 1, 10},
                {50, 50, 100}
            }
        );
        assertClose(1.41, Sbc2002FinalAlgorithms.minimumBoardLength(case1), 1e-2);
        assertClose(1.00, Sbc2002FinalAlgorithms.minimumBoardLength(case2), 1e-2);

        List<Sbc2002FinalAlgorithms.WallSegment> extra = fromTriples(
            new int[][] {
                {0, 0, 5},
                {2, -1, -2}
            }
        );
        assertClose(0.0, Sbc2002FinalAlgorithms.minimumBoardLength(extra), 1e-9);
    }

    private static List<Sbc2002FinalAlgorithms.WallSegment> fromTriples(int[][] triples) {
        List<Sbc2002FinalAlgorithms.WallSegment> walls = new ArrayList<>();
        for (int[] t : triples) {
            walls.add(Sbc2002FinalAlgorithms.WallSegment.fromInput(t[0], t[1], t[2]));
        }
        return walls;
    }

    private static void testProblemD() {
        int[] answer1 = Sbc2002FinalAlgorithms.chooseMindtBoxes(12, 9, new int[] {5, 2, 8, 5});
        assertNotNull(answer1);
        assertArrayEquals(new int[] {1, 2, 4}, answer1);

        int[] answer2 = Sbc2002FinalAlgorithms.chooseMindtBoxes(100, 120, new int[] {21, 32, 110, 54, 3});
        assertNull(answer2);

        int[] extra = Sbc2002FinalAlgorithms.chooseMindtBoxes(0, 5, new int[] {2, 3});
        assertNotNull(extra);
        assertEquals(0, extra.length);
    }

    private static void testProblemE() {
        Sbc2002FinalAlgorithms.IntPoint[] case1 = {
            new Sbc2002FinalAlgorithms.IntPoint(0, 0),
            new Sbc2002FinalAlgorithms.IntPoint(9, 4),
            new Sbc2002FinalAlgorithms.IntPoint(-8, 8),
            new Sbc2002FinalAlgorithms.IntPoint(-10, -2),
            new Sbc2002FinalAlgorithms.IntPoint(4, -8)
        };
        Sbc2002FinalAlgorithms.IntPoint[] case2 = {
            new Sbc2002FinalAlgorithms.IntPoint(0, 0),
            new Sbc2002FinalAlgorithms.IntPoint(3, 6),
            new Sbc2002FinalAlgorithms.IntPoint(-5, 7),
            new Sbc2002FinalAlgorithms.IntPoint(-4, -6),
            new Sbc2002FinalAlgorithms.IntPoint(10, -10),
            new Sbc2002FinalAlgorithms.IntPoint(3, 5)
        };
        assertClose(92.00, Sbc2002FinalAlgorithms.minimumWrappingArea(2, case1), 1e-2);
        assertClose(74.00, Sbc2002FinalAlgorithms.minimumWrappingArea(2, case2), 1e-2);

        // Caso extra com 4 pontos além da origem: apenas duas partições cíclicas possíveis.
        // Ambas geram área total 5.50.
        Sbc2002FinalAlgorithms.IntPoint[] extra = {
            new Sbc2002FinalAlgorithms.IntPoint(0, 0),
            new Sbc2002FinalAlgorithms.IntPoint(2, 0),
            new Sbc2002FinalAlgorithms.IntPoint(1, 3),
            new Sbc2002FinalAlgorithms.IntPoint(-2, 1),
            new Sbc2002FinalAlgorithms.IntPoint(-1, -2)
        };
        assertClose(5.50, Sbc2002FinalAlgorithms.minimumWrappingArea(2, extra), 1e-2);
    }

    private static void testProblemF() {
        int[][] friends1 = {
            {1, 2},
            {0, 2, 4, 3},
            {4},
            {},
            {3, 0}
        };
        List<Sbc2002FinalAlgorithms.SpamMessage> messages1 = List.of(
            new Sbc2002FinalAlgorithms.SpamMessage(0, 2, 4, "poor", "rich", "millionaire"),
            new Sbc2002FinalAlgorithms.SpamMessage(4, 3, 10, "sad", "normal", "happy")
        );
        String[] names1 = {"Bob", "Paul", "Mary", "Alice", "Julia"};
        List<String> out1 = Sbc2002FinalAlgorithms.spamAttributes(friends1, messages1, names1);
        assertListEquals(
            List.of(
                "Bob: rich sad",
                "Paul: millionaire normal",
                "Mary: poor sad",
                "Alice: poor sad",
                "Julia: rich sad"
            ),
            out1
        );

        int[][] friends2 = {
            {1},
            {},
            {}
        };
        List<Sbc2002FinalAlgorithms.SpamMessage> messages2 = List.of(
            new Sbc2002FinalAlgorithms.SpamMessage(0, 1, 2, "low", "mid", "high")
        );
        String[] names2 = {"A", "B", "C"};
        List<String> out2 = Sbc2002FinalAlgorithms.spamAttributes(friends2, messages2, names2);
        assertListEquals(List.of("A: mid", "B: low", "C: low"), out2);
    }

    private static void testProblemG() {
        int[][] std1 = {
            {250, 251, 249, 250},
            {251, 120, 245, 248},
            {248, 5, 190, 247},
            {5, 5, 180, 246}
        };
        int[][] scan1 = {
            {0, 1, 240, 240},
            {250, 2, 250, 254},
            {244, 251, 255, 253},
            {230, 250, 250, 252}
        };
        assertClose(93.75, Sbc2002FinalAlgorithms.maximumConfidence(std1, scan1), 1e-2);

        int[][] std2 = {
            {250, 250, 250},
            {150, 0, 150},
            {250, 2, 250}
        };
        int[][] scan2 = {
            {253, 150, 253},
            {0, 2, 248},
            {251, 150, 250}
        };
        assertClose(100.00, Sbc2002FinalAlgorithms.maximumConfidence(std2, scan2), 1e-2);

        int[][] std3 = {
            {255, 255, 255, 255, 255},
            {255, 0, 255, 0, 0},
            {255, 0, 0, 255, 255},
            {255, 255, 0, 255, 255},
            {255, 255, 255, 255, 0}
        };
        int[][] scan3 = {
            {255, 0, 255, 255, 0},
            {255, 0, 255, 255, 255},
            {255, 255, 0, 0, 255},
            {255, 0, 0, 255, 255},
            {154, 154, 255, 255, 255}
        };
        assertClose(92.00, Sbc2002FinalAlgorithms.maximumConfidence(std3, scan3), 1e-2);

        // Caso extra que exige reflexão horizontal para atingir 100%.
        int[][] std4 = new int[4][4];
        std4[0][0] = 255;
        std4[1][2] = 255;
        std4[3][1] = 255;
        int[][] scan4 = {
            {0, 0, 0, 255},
            {0, 255, 0, 0},
            {0, 0, 0, 0},
            {0, 0, 255, 0}
        };
        assertClose(100.00, Sbc2002FinalAlgorithms.maximumConfidence(std4, scan4), 1e-2);
    }

    private static void testProblemH() {
        long result1 = Sbc2002FinalAlgorithms.minimumShoppingCostCents(
            new int[] {1, 1, 2, 20},
            new int[] {2, 1, 20, 1, 5, 2, 20, 20},
            new long[] {29, 30, 15, 100, 5, 1000, 2000, 1000}
        );
        assertEquals(2130L, result1);

        long result2 = Sbc2002FinalAlgorithms.minimumShoppingCostCents(
            new int[] {1, 2},
            new int[] {3, 4, 2, 1, 2},
            new long[] {100, 100, 1, 100, 150}
        );
        assertEquals(250L, result2);

        long result3 = Sbc2002FinalAlgorithms.minimumShoppingCostCents(
            new int[] {1, 2},
            new int[] {2, 1, 1},
            new long[] {5, 1000, 300}
        );
        assertEquals(-1L, result3);

        long extra = Sbc2002FinalAlgorithms.minimumShoppingCostCents(
            new int[] {7, 7},
            new int[] {7, 8, 7, 7},
            new long[] {900, 100, 500, 700}
        );
        assertEquals(1200L, extra); // escolhe posições 3 e 4 (5.00 + 7.00)
    }

    private static void assertTrue(boolean value) {
        if (!value) {
            throw new AssertionError("Esperava true.");
        }
    }

    private static void assertFalse(boolean value) {
        if (value) {
            throw new AssertionError("Esperava false.");
        }
    }

    private static void assertEquals(long expected, long actual) {
        if (expected != actual) {
            throw new AssertionError("Esperado " + expected + ", obtido " + actual);
        }
    }

    private static void assertEquals(int expected, int actual) {
        if (expected != actual) {
            throw new AssertionError("Esperado " + expected + ", obtido " + actual);
        }
    }

    private static void assertArrayEquals(int[] expected, int[] actual) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError("Vetores diferentes. Esperado " + Arrays.toString(expected)
                + ", obtido " + Arrays.toString(actual));
        }
    }

    private static void assertNull(Object value) {
        if (value != null) {
            throw new AssertionError("Esperava null.");
        }
    }

    private static void assertNotNull(Object value) {
        if (value == null) {
            throw new AssertionError("Esperava valor não nulo.");
        }
    }

    private static void assertClose(double expected, double actual, double eps) {
        if (Math.abs(expected - actual) > eps) {
            throw new AssertionError("Esperado ~" + expected + ", obtido " + actual);
        }
    }

    private static void assertListEquals(List<String> expected, List<String> actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Listas diferentes.\nEsperado: " + expected + "\nObtido: " + actual);
        }
    }
}
