package tetris.pruebas;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import tetris.consola.ComandoInvalidoException;
import tetris.consola.Consola;
import tetris.modelo.GeneradorPiezas;
import tetris.modelo.Juego;
import tetris.modelo.Tablero;
import tetris.modelo.TipoPieza;

/** Casos de las reglas del juego, del generador y de la consola. */
final class PruebasJuego {

    private PruebasJuego() {
    }

    static void ejecutar(RegistroPruebas r) {
        r.seccion("Juego");
        r.registrar("CP-J01", "La pieza aparece en la fila 0 y centrada; la partida esta en curso", PruebasJuego::cpJ01);
        r.registrar("CP-J02", "La pieza se mueve hasta la pared y ahi se detiene", PruebasJuego::cpJ02);
        r.registrar("CP-J03", "Junto a la pared, la I gira corriendose dos columnas", PruebasJuego::cpJ03);
        r.registrar("CP-J04", "Un giro sin ninguna posicion libre se rechaza y la pieza no cambia", PruebasJuego::cpJ04);
        r.registrar("CP-J05", "La caida rapida fija la pieza en el fondo y sale la siguiente", PruebasJuego::cpJ05);
        r.registrar("CP-J06", "Completar una fila la borra y suma 100 x nivel", PruebasJuego::cpJ06);
        r.registrar("CP-J07", "Un Tetris suma 800 x nivel y el nivel sube cada 10 lineas", PruebasJuego::cpJ07);
        r.registrar("CP-J08", "Si la pieza nueva no cabe, la partida termina y se ignoran las ordenes", PruebasJuego::cpJ08);
        r.registrar("CP-J09", "Bolsa de 7: cada grupo de 7 piezas trae los 7 tipos", PruebasJuego::cpJ09);
        r.registrar("CP-J10", "La misma semilla produce la misma secuencia de piezas", PruebasJuego::cpJ10);
        r.registrar("CP-J11", "La vista previa coincide con la pieza que luego sale", PruebasJuego::cpJ11);
        r.registrar("CP-J12", "La consola traduce letras en ordenes y rechaza las desconocidas", PruebasJuego::cpJ12);
        r.registrar("CP-J13", "Enter baja la pieza una fila; en el fondo la fija", PruebasJuego::cpJ13);
        r.registrar("CP-J14", "Las celdas de la pieza actual son una copia: cambiarlas no altera el juego", PruebasJuego::cpJ14);
    }

    private static Juego juegoCon(Tablero tablero, TipoPieza... secuencia) {
        return new Juego(tablero, new GeneradorFijo(secuencia));
    }

    private static boolean cpJ01() {
        Juego j = juegoCon(new Tablero(), TipoPieza.T);
        return Arrays.deepEquals(j.getCeldasPiezaActual(), new int[][] {{0, 4}, {1, 3}, {1, 4}, {1, 5}})
                && !j.estaTerminado();
    }

    private static boolean cpJ02() {
        Juego j = juegoCon(new Tablero(), TipoPieza.T);
        int pasos = 0;
        while (j.moverIzquierda()) {
            pasos++;
        }
        return pasos == 3
                && Arrays.deepEquals(j.getCeldasPiezaActual(), new int[][] {{0, 1}, {1, 0}, {1, 1}, {1, 2}});
    }

    private static boolean cpJ03() {
        Juego j = juegoCon(new Tablero(), TipoPieza.I);
        j.rotarHorario();                        // vertical, en la columna 5
        while (j.moverIzquierda()) {
            // hasta la pared
        }
        boolean giro = j.rotarHorario();         // sin correrse no cabe: se corre 2 columnas
        return giro && Arrays.deepEquals(j.getCeldasPiezaActual(),
                new int[][] {{2, 0}, {2, 1}, {2, 2}, {2, 3}});
    }

    private static boolean cpJ04() {
        Tablero t = new Tablero();
        t.fijar(new int[][] {{2, 4}, {0, 5}, {0, 3}}, TipoPieza.Z);   // tapan los 3 giros posibles
        Juego j = juegoCon(t, TipoPieza.T);
        int[][] antes = j.getCeldasPiezaActual();
        boolean horario = j.rotarHorario();
        boolean antihorario = j.rotarAntihorario();
        return !horario && !antihorario && Arrays.deepEquals(antes, j.getCeldasPiezaActual());
    }

    private static boolean cpJ05() {
        Tablero t = new Tablero();
        Juego j = juegoCon(t, TipoPieza.O, TipoPieza.T);
        j.caidaRapida();
        return t.getCelda(18, 4) == TipoPieza.O && t.getCelda(19, 5) == TipoPieza.O
                && Arrays.deepEquals(j.getCeldasPiezaActual(), new int[][] {{0, 4}, {1, 3}, {1, 4}, {1, 5}});
    }

    private static boolean cpJ06() {
        Tablero t = new Tablero();
        for (int c = 0; c < 10; c++) {
            if (c != 4 && c != 5) {
                t.fijar(PruebasTablero.una(19, c), TipoPieza.L);
            }
        }
        Juego j = juegoCon(t, TipoPieza.O);
        j.caidaRapida();                         // la O completa la fila 19
        return j.getLineas() == 1 && j.getPuntos() == 100
                && t.getCelda(19, 4) == TipoPieza.O && PruebasTablero.contar(t) == 2;
    }

    /** Llena las filas 16 a 19 menos la columna 0 y suelta una I vertical en esa columna. */
    private static void hacerTetris(Juego j, Tablero t) {
        for (int f = 16; f <= 19; f++) {
            for (int c = 1; c < 10; c++) {
                t.fijar(PruebasTablero.una(f, c), TipoPieza.L);
            }
        }
        j.rotarHorario();
        while (j.moverIzquierda()) {
            // hasta la pared
        }
        j.caidaRapida();
    }

    private static boolean cpJ07() {
        Tablero t = new Tablero();
        Juego j = juegoCon(t, TipoPieza.I);
        hacerTetris(j, t);
        boolean primero = j.getPuntos() == 800 && j.getLineas() == 4 && j.getNivel() == 1;
        hacerTetris(j, t);
        hacerTetris(j, t);                       // 12 lineas: nivel 2
        boolean nivel2 = j.getPuntos() == 2400 && j.getNivel() == 2;
        hacerTetris(j, t);                       // ahora cada Tetris vale 800 x 2
        return primero && nivel2 && j.getPuntos() == 4000 && PruebasTablero.contar(t) == 0;
    }

    private static boolean cpJ08() {
        Tablero t = new Tablero();
        Juego j = juegoCon(t, TipoPieza.O);
        int soltadas = 0;
        while (!j.estaTerminado() && soltadas < 20) {
            j.caidaRapida();                     // las O se apilan en las columnas 4 y 5
            soltadas++;
        }
        int bloques = PruebasTablero.contar(t);
        boolean ignora = !j.moverIzquierda() && !j.rotarHorario() && !j.bajar();
        j.caidaRapida();
        return soltadas == 10 && ignora && PruebasTablero.contar(t) == bloques
                && j.getCeldasPiezaActual().length == 0;
    }

    private static boolean cpJ09() {
        for (long semilla = 1; semilla <= 20; semilla++) {
            GeneradorPiezas g = new GeneradorPiezas(semilla);
            for (int bolsa = 0; bolsa < 5; bolsa++) {
                Set<TipoPieza> vistos = EnumSet.noneOf(TipoPieza.class);
                for (int i = 0; i < 7; i++) {
                    vistos.add(g.siguiente().getTipo());
                }
                if (vistos.size() != 7) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean cpJ10() {
        GeneradorPiezas a = new GeneradorPiezas(42L);
        GeneradorPiezas b = new GeneradorPiezas(42L);
        for (int i = 0; i < 50; i++) {
            if (a.siguiente().getTipo() != b.siguiente().getTipo()) {
                return false;
            }
        }
        return true;
    }

    private static boolean cpJ11() {
        GeneradorPiezas g = new GeneradorPiezas(7L);
        for (int i = 0; i < 20; i++) {
            TipoPieza vista = g.verSiguiente();
            if (g.verSiguiente() != vista || g.siguiente().getTipo() != vista) {
                return false;
            }
        }
        return true;
    }

    private static boolean cpJ12() throws ComandoInvalidoException {
        Juego j = juegoCon(new Tablero(), TipoPieza.T);
        Consola consola = new Consola(j, null, null, null);
        consola.ejecutar("aa");
        boolean movio = Arrays.deepEquals(j.getCeldasPiezaActual(), new int[][] {{0, 2}, {1, 1}, {1, 2}, {1, 3}});
        boolean rechazo = false;
        try {
            consola.ejecutar("ak");              // la a se ejecuta; la k no es una orden
        } catch (ComandoInvalidoException e) {
            rechazo = true;
        }
        return movio && rechazo
                && Arrays.deepEquals(j.getCeldasPiezaActual(), new int[][] {{0, 1}, {1, 0}, {1, 1}, {1, 2}});
    }

    private static boolean cpJ13() throws ComandoInvalidoException {
        Tablero t = new Tablero();
        Juego j = juegoCon(t, TipoPieza.T);
        Consola consola = new Consola(j, null, null, null);
        consola.ejecutar("");
        boolean bajoUna = Arrays.deepEquals(j.getCeldasPiezaActual(), new int[][] {{1, 4}, {2, 3}, {2, 4}, {2, 5}});
        for (int i = 0; i < 18; i++) {
            consola.ejecutar("");                // 17 filas mas hasta el fondo y una vez mas para fijarla
        }
        return bajoUna && t.getCelda(19, 3) == TipoPieza.T && PruebasTablero.contar(t) == 4
                && Arrays.deepEquals(j.getCeldasPiezaActual(), new int[][] {{0, 4}, {1, 3}, {1, 4}, {1, 5}});
    }

    private static boolean cpJ14() {
        Juego j = juegoCon(new Tablero(), TipoPieza.T);
        int[][] celdas = j.getCeldasPiezaActual();
        celdas[0][0] = 99;
        return j.getCeldasPiezaActual()[0][0] == 0;
    }
}
