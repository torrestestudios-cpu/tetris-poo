package tetris.modelo;

import java.util.Arrays;

/**
 * La matriz de juego (fila 0 arriba, columna 0 a la izquierda). Cada celda
 * guarda el tipo de la pieza que dejó ese bloque, o null si está vacía.
 * Decide si una pieza cabe, la fija y borra las filas completas.
 */
public class Tablero {

    private final TipoPieza[][] celdas;

    /** Tablero estándar de 20 filas y 10 columnas. */
    public Tablero() {
        this(20, 10);
    }

    /**
     * Tablero vacío de las medidas dadas (útil para las pruebas).
     *
     * @param filas    cantidad de filas (al menos 4)
     * @param columnas cantidad de columnas (al menos 4)
     * @throws IllegalArgumentException si algún lado es menor que 4, porque la I mide 4
     */
    public Tablero(int filas, int columnas) {
        if (filas < 4 || columnas < 4) {
            throw new IllegalArgumentException("El tablero debe medir al menos 4 x 4");
        }
        celdas = new TipoPieza[filas][columnas];   // Java llena el arreglo con null: vacío
    }

    public int getFilas() {
        return celdas.length;
    }

    public int getColumnas() {
        return celdas[0].length;
    }

    /**
     * Lee una celda.
     *
     * @param fila    fila de la celda
     * @param columna columna de la celda
     * @return el tipo de pieza que dejó el bloque, o null si está vacía
     * @throws PosicionInvalidaException si la celda está fuera del tablero
     */
    public TipoPieza getCelda(int fila, int columna) {
        if (!estaDentro(fila, columna)) {
            throw new PosicionInvalidaException("La celda (" + fila + ", " + columna + ") esta fuera del tablero");
        }
        return celdas[fila][columna];
    }

    /**
     * Detección de colisiones. Chocar es normal en Tetris (pasa cada vez que
     * una pieza toca el piso o una pared): por eso devuelve un boolean y no
     * lanza una excepción.
     *
     * @param posiciones pares {fila, columna}
     * @return true si todas están dentro del tablero y vacías
     */
    public boolean puedeColocar(int[][] posiciones) {
        for (int[] p : posiciones) {
            if (!estaDentro(p[0], p[1]) || celdas[p[0]][p[1]] != null) {
                return false;
            }
        }
        return true;
    }

    public boolean puedeColocar(Pieza pieza) {
        return puedeColocar(pieza.getCeldas());
    }

    /**
     * Escribe el tipo en esas posiciones.
     *
     * @param posiciones pares {fila, columna}
     * @param tipo       tipo de pieza que se escribe
     * @throws PosicionInvalidaException si alguna posición está fuera u
     *         ocupada (quien llama no revisó antes); el tablero no cambia
     */
    public void fijar(int[][] posiciones, TipoPieza tipo) {
        if (!puedeColocar(posiciones)) {
            throw new PosicionInvalidaException("No se puede fijar: hay celdas fuera del tablero u ocupadas");
        }
        for (int[] p : posiciones) {
            celdas[p[0]][p[1]] = tipo;
        }
    }

    public void fijar(Pieza pieza) {
        fijar(pieza.getCeldas(), pieza.getTipo());
    }

    /**
     * Borra las filas completas y baja las de arriba, en una sola pasada de
     * abajo hacia arriba: {@code origen} lee cada fila y {@code destino} marca
     * dónde se copia la siguiente fila que sobrevive.
     *
     * @return cuántas filas se borraron (0 a 4)
     */
    public int limpiarLineas() {
        int borradas = 0;
        int destino = celdas.length - 1;
        for (int origen = celdas.length - 1; origen >= 0; origen--) {
            if (filaCompleta(origen)) {
                borradas++;
            } else {
                if (destino != origen) {
                    // Se copian los valores y no la referencia: así dos filas
                    // nunca comparten el mismo arreglo.
                    System.arraycopy(celdas[origen], 0, celdas[destino], 0, celdas[origen].length);
                }
                destino--;
            }
        }
        for (int f = destino; f >= 0; f--) {
            Arrays.fill(celdas[f], null);
        }
        return borradas;
    }

    private boolean estaDentro(int fila, int columna) {
        return fila >= 0 && fila < celdas.length && columna >= 0 && columna < celdas[0].length;
    }

    private boolean filaCompleta(int fila) {
        for (TipoPieza bloque : celdas[fila]) {
            if (bloque == null) {
                return false;
            }
        }
        return true;
    }
}
