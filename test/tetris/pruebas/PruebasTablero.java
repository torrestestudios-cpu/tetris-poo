package tetris.pruebas;

import tetris.modelo.Pieza;
import tetris.modelo.PosicionInvalidaException;
import tetris.modelo.Tablero;
import tetris.modelo.TipoPieza;

/** Casos del módulo del tablero. */
final class PruebasTablero {

    private PruebasTablero() {
    }

    static void ejecutar(RegistroPruebas r) {
        r.seccion("Tablero");
        r.registrar("CP-T01", "Un tablero nuevo mide 20 x 10 y esta vacio", PruebasTablero::cpT01);
        r.registrar("CP-T02", "puedeColocar rechaza piezas que salen por cualquier borde", PruebasTablero::cpT02);
        r.registrar("CP-T03", "puedeColocar rechaza piezas que se superponen a bloques fijados", PruebasTablero::cpT03);
        r.registrar("CP-T04", "fijar escribe el tipo de la pieza en sus 4 celdas", PruebasTablero::cpT04);
        r.registrar("CP-T05", "fijar en posicion invalida lanza excepcion y no cambia el tablero", PruebasTablero::cpT05);
        r.registrar("CP-T06", "getCelda fuera del tablero lanza PosicionInvalidaException", PruebasTablero::cpT06);
        r.registrar("CP-T07", "Una fila completa se borra y lo de arriba baja una fila", PruebasTablero::cpT07);
        r.registrar("CP-T08", "Dos filas completas no contiguas se borran sin desordenar el resto", PruebasTablero::cpT08);
        r.registrar("CP-T09", "Cuatro filas completas (Tetris) se borran de una vez", PruebasTablero::cpT09);
        r.registrar("CP-T10", "Sin filas completas, limpiarLineas devuelve 0 y no cambia nada", PruebasTablero::cpT10);
        r.registrar("CP-T11", "El constructor rechaza lados menores que 4", PruebasTablero::cpT11);
        r.registrar("CP-T12", "Despues de borrar lineas, cada fila sigue siendo un arreglo independiente", PruebasTablero::cpT12);
    }

    /** Las posiciones de una fila entera. */
    static int[][] filaEntera(int fila, int columnas) {
        int[][] posiciones = new int[columnas][];
        for (int c = 0; c < columnas; c++) {
            posiciones[c] = new int[] {fila, c};
        }
        return posiciones;
    }

    static int[][] una(int fila, int columna) {
        return new int[][] {{fila, columna}};
    }

    /** Cuántas celdas ocupadas hay. */
    static int contar(Tablero t) {
        int total = 0;
        for (int f = 0; f < t.getFilas(); f++) {
            for (int c = 0; c < t.getColumnas(); c++) {
                if (t.getCelda(f, c) != null) {
                    total++;
                }
            }
        }
        return total;
    }

    private static boolean cpT01() {
        Tablero t = new Tablero();
        return t.getFilas() == 20 && t.getColumnas() == 10 && contar(t) == 0;
    }

    private static boolean cpT02() {
        Tablero t = new Tablero();
        Pieza izquierda = TipoPieza.T.crearPieza();
        izquierda.colocarEn(5, -1);       // la columna 0 de la matriz cae fuera
        Pieza derecha = TipoPieza.T.crearPieza();
        derecha.colocarEn(5, 8);          // la columna 2 de la matriz cae en la 10
        Pieza abajo = TipoPieza.T.crearPieza();
        abajo.colocarEn(19, 3);           // la fila 1 de la matriz cae en la 20
        Pieza arriba = TipoPieza.T.crearPieza();
        arriba.colocarEn(-1, 3);          // la fila 0 de la matriz cae en la -1
        Pieza adentro = TipoPieza.T.crearPieza();
        adentro.colocarEn(18, 7);
        return !t.puedeColocar(izquierda) && !t.puedeColocar(derecha)
                && !t.puedeColocar(abajo) && !t.puedeColocar(arriba) && t.puedeColocar(adentro);
    }

    private static boolean cpT03() {
        Tablero t = new Tablero();
        t.fijar(una(6, 4), TipoPieza.Z);
        Pieza encima = TipoPieza.T.crearPieza();
        encima.colocarEn(5, 3);           // ocupa (6, 4)
        Pieza alLado = TipoPieza.T.crearPieza();
        alLado.colocarEn(5, 5);
        return !t.puedeColocar(encima) && t.puedeColocar(alLado);
    }

    private static boolean cpT04() {
        Tablero t = new Tablero();
        Pieza p = TipoPieza.T.crearPieza();
        p.colocarEn(18, 0);
        t.fijar(p);
        for (int[] celda : p.getCeldas()) {
            if (t.getCelda(celda[0], celda[1]) != TipoPieza.T) {
                return false;
            }
        }
        return contar(t) == 4;
    }

    private static boolean cpT05() {
        Tablero t = new Tablero();
        Pieza fuera = TipoPieza.I.crearPieza();
        fuera.colocarEn(0, 8);            // dos bloques caen fuera, a la derecha
        boolean lanzo = false;
        try {
            t.fijar(fuera);
        } catch (PosicionInvalidaException e) {
            lanzo = true;
        }
        return lanzo && contar(t) == 0;
    }

    private static boolean cpT06() {
        Tablero t = new Tablero();
        int lanzadas = 0;
        int[][] fuera = {{-1, 0}, {20, 0}, {0, -1}, {0, 10}};
        for (int[] p : fuera) {
            try {
                t.getCelda(p[0], p[1]);
            } catch (PosicionInvalidaException e) {
                lanzadas++;
            }
        }
        return lanzadas == fuera.length;
    }

    private static boolean cpT07() {
        Tablero t = new Tablero();
        t.fijar(filaEntera(19, 10), TipoPieza.I);
        t.fijar(una(18, 3), TipoPieza.T);
        int borradas = t.limpiarLineas();
        return borradas == 1 && t.getCelda(19, 3) == TipoPieza.T && contar(t) == 1;
    }

    private static boolean cpT08() {
        Tablero t = new Tablero();
        t.fijar(filaEntera(19, 10), TipoPieza.I);
        t.fijar(filaEntera(17, 10), TipoPieza.I);
        t.fijar(una(18, 2), TipoPieza.S);     // entre las dos completas: baja 1
        t.fijar(una(16, 5), TipoPieza.L);     // encima de las dos: baja 2
        int borradas = t.limpiarLineas();
        return borradas == 2 && t.getCelda(19, 2) == TipoPieza.S
                && t.getCelda(18, 5) == TipoPieza.L && contar(t) == 2;
    }

    private static boolean cpT09() {
        Tablero t = new Tablero();
        for (int f = 16; f <= 19; f++) {
            t.fijar(filaEntera(f, 10), TipoPieza.I);
        }
        t.fijar(una(15, 7), TipoPieza.J);
        int borradas = t.limpiarLineas();
        return borradas == 4 && t.getCelda(19, 7) == TipoPieza.J && contar(t) == 1;
    }

    private static boolean cpT10() {
        Tablero t = new Tablero();
        t.fijar(una(19, 0), TipoPieza.O);
        t.fijar(una(18, 9), TipoPieza.Z);
        int borradas = t.limpiarLineas();
        return borradas == 0 && t.getCelda(19, 0) == TipoPieza.O
                && t.getCelda(18, 9) == TipoPieza.Z && contar(t) == 2;
    }

    private static boolean cpT11() {
        int rechazos = 0;
        int[][] medidas = {{3, 10}, {20, 3}, {0, 0}};
        for (int[] m : medidas) {
            try {
                new Tablero(m[0], m[1]);
            } catch (IllegalArgumentException e) {
                rechazos++;
            }
        }
        return rechazos == medidas.length && new Tablero(4, 4).getFilas() == 4;
    }

    private static boolean cpT12() {
        Tablero t = new Tablero();
        t.fijar(filaEntera(19, 10), TipoPieza.I);
        t.limpiarLineas();
        for (int f = 0; f < t.getFilas(); f++) {
            t.fijar(una(f, f % t.getColumnas()), TipoPieza.T);
            if (contar(t) != f + 1) {
                return false;   // una escritura apareció en dos filas: comparten arreglo
            }
        }
        return true;
    }
}
