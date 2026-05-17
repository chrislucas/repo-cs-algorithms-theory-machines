package maratona2011;

/**
 * Problema G - Guarda Costeira (Maratona SBC 2011)
 *
 * Fugitivo no ponto (D,0) movendo-se em +y a VF nos. Guarda no (0,0)
 * que se move em qualquer direcao a VG nos. Linha de aguas
 * internacionais em y = 12 milhas nauticas. Verificar se o guarda
 * pode interceptar o fugitivo em algum t com VF*t <= 12.
 *
 * Para interceptacao no tempo t:
 *   sqrt(D^2 + (VF*t)^2) <= VG * t
 *   D^2 <= (VG^2 - VF^2) * t^2          (so faz sentido se VG > VF)
 *   t_min = D / sqrt(VG^2 - VF^2)
 *
 * Precisa: VF * t_min <= 12
 *   =>  D * VF / sqrt(VG^2 - VF^2) <= 12
 *   =>  D^2 * VF^2 <= 144 * (VG^2 - VF^2)        (com VG > VF)
 *
 * Para evitar floats, usamos comparacao inteira (todos inteiros pequenos).
 * Empate (igualdade) eh suficiente -- o problema usa "alcancar antes de
 * ultrapassar" e o exemplo "9 12 15" retorna 'S' com igualdade.
 *
 * Complexidade: O(1).
 */
public final class ProblemaG {

    private ProblemaG() {}

    public static char alcanca(int d, int vf, int vg) {
        if (vg <= vf) {
            // Velocidade do guarda menor ou igual: nunca alcanca.
            // (caso vg == vf: distancia guarda-fugitivo nao diminui)
            return 'N';
        }
        long lhs = (long) d * d * (long) vf * vf;
        long rhs = 144L * ((long) vg * vg - (long) vf * vf);
        return lhs <= rhs ? 'S' : 'N';
    }
}
