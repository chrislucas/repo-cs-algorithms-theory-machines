import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

/**
 * Problema A - Grandpa's Rubik Cube (Maratona SBC / ICPC 2002).
 *
 * <p>Dada uma configuracao inicial do cubo e uma lista de rotacoes, devemos
 * dizer se, ao final, o cubo fica "resolvido" (cada uma das 6 faces com uma
 * unica cor). Como nao se pede o numero de movimentos, basta <b>simular</b> as
 * rotacoes e checar as faces. Cada rotacao mexe 20 adesivos, entao o custo total
 * e O(numero de rotacoes).
 *
 * <p>O ponto delicado e acertar a geometria. Em vez de escrever a mao os ciclos
 * de cada giro (propenso a erro), modelamos cada adesivo por sua posicao 3D e
 * pela normal externa da face em que esta. Um giro de uma face e simplesmente
 * uma rotacao de 90&deg; (em torno da normal externa daquela face) aplicada a
 * todos os adesivos da "fatia" correspondente - tanto a posicao quanto a normal
 * giram. Assim os ciclos sao deduzidos automaticamente e sem ambiguidade.
 *
 * <p>As faces sao numeradas como na Figura 3b do enunciado: a faixa central, da
 * esquerda para a direita, traz as faces 1, 2, 3 e 4 (Esquerda, Frente, Direita,
 * Tras); a face 5 e a de cima e a face 6 e a de baixo. Uma rotacao positiva e no
 * sentido horario (vista de fora da face) e a negativa, anti-horaria.
 */
public final class ProblemA_RubikCube {

    private ProblemA_RubikCube() {
    }

    // Identificadores de faces conforme a Figura 3b do enunciado.
    private static final int LEFT = 1, FRONT = 2, RIGHT = 3, BACK = 4, UP = 5, DOWN = 6;

    private static final int STICKERS = 54;

    // Geometria pre-computada dos 54 adesivos.
    private static final int[][] POSITION = new int[STICKERS][3]; // (x, y, z) em {-1,0,1}
    private static final int[][] NORMAL = new int[STICKERS][3];   // normal externa da face
    private static final int[] LOCATION_BY_KEY = new int[27 * 6]; // (posicao, normal) -> adesivo

    static {
        buildGeometry();
    }

    /** Normal externa de cada face (indexada pelo id da face). */
    private static int[] faceNormal(int face) {
        switch (face) {
            case LEFT:  return new int[]{-1, 0, 0};
            case RIGHT: return new int[]{1, 0, 0};
            case FRONT: return new int[]{0, 0, 1};
            case BACK:  return new int[]{0, 0, -1};
            case UP:    return new int[]{0, 1, 0};
            case DOWN:  return new int[]{0, -1, 0};
            default:    throw new IllegalArgumentException("face " + face);
        }
    }

    /**
     * Verifica se, partindo da configuracao dada, a sequencia de rotacoes leva a
     * uma posicao vitoriosa (cada face monocromatica).
     *
     * @param colors    cor de cada adesivo, indexado por {@link #stickerIndex(int, int)}
     * @param rotations lista de rotacoes (face com sinal); +k horario, -k anti-horario
     * @return true se o cubo termina resolvido
     */
    public static boolean leadsToWin(char[] colors, int[] rotations) {
        char[] state = colors.clone();
        for (int rotation : rotations) {
            state = applyRotation(state, rotation);
        }
        return isSolved(state);
    }

    /** Aplica uma rotacao (face com sinal) e devolve o novo estado. */
    static char[] applyRotation(char[] colors, int signedFace) {
        int face = Math.abs(signedFace);
        boolean clockwise = signedFace > 0;
        int[] normal = faceNormal(face);
        int axis = axisOf(normal);
        int layerValue = normal[axis];

        char[] next = colors.clone();
        for (int sticker = 0; sticker < STICKERS; sticker++) {
            if (POSITION[sticker][axis] != layerValue) {
                continue; // adesivo fora da fatia que gira
            }
            int[] newPosition = rotate(POSITION[sticker], normal, clockwise);
            int[] newNormal = rotate(NORMAL[sticker], normal, clockwise);
            int destination = LOCATION_BY_KEY[key(newPosition, newNormal)];
            next[destination] = colors[sticker]; // a cor do adesivo vai para o novo lugar
        }
        return next;
    }

    /** Todas as faces estao com uma unica cor? */
    private static boolean isSolved(char[] colors) {
        for (int face = 1; face <= 6; face++) {
            int base = (face - 1) * 9;
            char reference = colors[base];
            for (int pos = 1; pos < 9; pos++) {
                if (colors[base + pos] != reference) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Rotaciona o vetor v em 90&deg; em torno da normal externa n.
     *
     * <p>Para um giro horario visto de fora (do lado para o qual n aponta), a
     * formula de Rodrigues com &theta; = -90&deg; reduz-se a: a componente ao
     * longo de n e preservada e soma-se -(n &times; v). Para o anti-horario,
     * soma-se +(n &times; v).
     */
    private static int[] rotate(int[] v, int[] n, boolean clockwise) {
        int[] cross = cross(n, v);
        int axis = axisOf(n);
        int[] result = new int[3];
        result[axis] = v[axis]; // componente paralela a n nao muda
        for (int i = 0; i < 3; i++) {
            if (i == axis) {
                continue;
            }
            result[i] = clockwise ? -cross[i] : cross[i];
        }
        return result;
    }

    private static int[] cross(int[] a, int[] b) {
        return new int[]{
                a[1] * b[2] - a[2] * b[1],
                a[2] * b[0] - a[0] * b[2],
                a[0] * b[1] - a[1] * b[0]
        };
    }

    private static int axisOf(int[] unitVector) {
        if (unitVector[0] != 0) return 0;
        if (unitVector[1] != 0) return 1;
        return 2;
    }

    // ----------------------- Construcao da geometria -----------------------

    /** Indice global do adesivo (face 1..6, posicao 0..8 na leitura do net). */
    public static int stickerIndex(int face, int position) {
        return (face - 1) * 9 + position;
    }

    private static void buildGeometry() {
        for (int face = 1; face <= 6; face++) {
            for (int position = 0; position < 9; position++) {
                int sticker = stickerIndex(face, position);
                int[] pos = positionOf(face, position);
                System.arraycopy(pos, 0, POSITION[sticker], 0, 3);
                System.arraycopy(faceNormal(face), 0, NORMAL[sticker], 0, 3);
            }
        }
        for (int sticker = 0; sticker < STICKERS; sticker++) {
            LOCATION_BY_KEY[key(POSITION[sticker], NORMAL[sticker])] = sticker;
        }
    }

    /**
     * Coordenada 3D de um adesivo a partir de (face, posicao). A posicao 0..8 e
     * lida linha a linha exatamente como a face aparece no "net" da Figura 3a.
     * Eixos: x para a direita, y para cima, z para a frente.
     */
    private static int[] positionOf(int face, int position) {
        int row = position / 3;
        int col = position % 3;
        switch (face) {
            case UP:    return new int[]{col - 1, 1, row - 1};
            case FRONT: return new int[]{col - 1, 1 - row, 1};
            case BACK:  return new int[]{1 - col, 1 - row, -1};
            case DOWN:  return new int[]{col - 1, -1, 1 - row};
            case LEFT:  return new int[]{-1, 1 - row, col - 1};
            case RIGHT: return new int[]{1, 1 - row, 1 - col};
            default:    throw new IllegalArgumentException("face " + face);
        }
    }

    /** Chave unica de (posicao 3D, normal) para a tabela reversa. */
    private static int key(int[] position, int[] normal) {
        int positionCode = (position[0] + 1) * 9 + (position[1] + 1) * 3 + (position[2] + 1);
        int axis = axisOf(normal);
        int normalCode = axis * 2 + (normal[axis] > 0 ? 1 : 0);
        return positionCode * 6 + normalCode;
    }

    // ------------------------------------------------------------------
    // Leitura/escrita apenas para validar a solucao contra os casos de teste.
    // ------------------------------------------------------------------

    // Linha/coluna base (em unidades do net 0..11) onde cada face e desenhada.
    // Faixa central da esquerda p/ direita = 1,2,3,4; topo = 5; base = 6.
    private static final int[] FACE_BASE_ROW = {0, 3, 3, 3, 3, 0, 6};
    private static final int[] FACE_BASE_COL = {0, 0, 3, 6, 9, 3, 3};

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        int tests = Integer.parseInt(reader.readLine().trim());
        StringBuilder out = new StringBuilder();
        for (int t = 0; t < tests; t++) {
            char[] colors = readCube(reader);
            int[] rotations = readRotations(reader);
            out.append(leadsToWin(colors, rotations) ? "Yes, grandpa!" : "No, you are wrong!")
               .append('\n');
        }
        System.out.print(out);
    }

    /** Le as 9 linhas do net e preenche as cores dos 54 adesivos. */
    private static char[] readCube(BufferedReader reader) throws IOException {
        char[][] grid = new char[9][];
        for (int r = 0; r < 9; r++) {
            grid[r] = padded(reader.readLine());
        }
        char[] colors = new char[STICKERS];
        for (int face = 1; face <= 6; face++) {
            int baseRow = FACE_BASE_ROW[face];
            int baseCol = FACE_BASE_COL[face];
            for (int position = 0; position < 9; position++) {
                int gridRow = baseRow + position / 3;
                int gridCol = (baseCol + position % 3) * 2; // os adesivos sao separados por espacos
                colors[stickerIndex(face, position)] = grid[gridRow][gridCol];
            }
        }
        return colors;
    }

    /** Garante uma linha longa o suficiente para indexar as colunas do net. */
    private static char[] padded(String line) {
        char[] padded = new char[64];
        java.util.Arrays.fill(padded, ' ');
        for (int i = 0; line != null && i < line.length() && i < padded.length; i++) {
            padded[i] = line.charAt(i);
        }
        return padded;
    }

    private static int[] readRotations(BufferedReader reader) throws IOException {
        StringTokenizer tokenizer = new StringTokenizer(reader.readLine());
        java.util.List<Integer> values = new java.util.ArrayList<>();
        while (tokenizer.hasMoreTokens()) {
            int value = Integer.parseInt(tokenizer.nextToken());
            if (value == 0) {
                break;
            }
            values.add(value);
        }
        int[] rotations = new int[values.size()];
        for (int i = 0; i < rotations.length; i++) {
            rotations[i] = values.get(i);
        }
        return rotations;
    }
}
