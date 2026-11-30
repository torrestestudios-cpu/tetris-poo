package tetris.modelo;

/**
 * Pieza de Tetris (tetrominó): cuatro bloques dentro de una matriz cuadrada.
 * La posición (fila, columna) es la casilla del tablero donde cae la esquina
 * superior izquierda de la matriz. La pieza no conoce el tablero: decidir si
 * cabe es trabajo de {@link Tablero}.
 */
public abstract class Pieza {

    /** Todo tetrominó tiene cuatro bloques. */
    public static final int BLOQUES = 4;

    private final TipoPieza tipo;
    private boolean[][] forma;
    private int fila;
    private int columna;

    /**
     * Las subclases pasan su tipo y su forma dibujada con '#', una cadena por
     * fila de la matriz.
     *
     * @param tipo   tipo de la pieza
     * @param dibujo filas de la matriz cuadrada
     */
    protected Pieza(TipoPieza tipo, String... dibujo) {
        this.tipo = tipo;
        this.forma = new boolean[dibujo.length][dibujo.length];
        for (int f = 0; f < dibujo.length; f++) {
            for (int c = 0; c < dibujo.length; c++) {
                forma[f][c] = dibujo[f].charAt(c) == '#';
            }
        }
    }

    public TipoPieza getTipo() {
        return tipo;
    }

    public int getTamano() {
        return forma.length;
    }

    /**
     * Coordenadas en el tablero de los cuatro bloques. Es un arreglo nuevo en
     * cada llamada: quien lo recibe no puede cambiar la pieza.
     *
     * @return 4 pares {fila, columna}, recorridos por filas
     */
    public int[][] getCeldas() {
        int[][] celdas = new int[BLOQUES][2];
        int i = 0;
        for (int f = 0; f < forma.length; f++) {
            for (int c = 0; c < forma.length; c++) {
                if (forma[f][c]) {
                    celdas[i][0] = fila + f;
                    celdas[i][1] = columna + c;
                    i++;
                }
            }
        }
        return celdas;
    }

    /**
     * Desplaza la pieza sin validar nada.
     *
     * @param dFila    filas que baja (negativo = sube)
     * @param dColumna columnas hacia la derecha (negativo = izquierda)
     */
    public void mover(int dFila, int dColumna) {
        fila += dFila;
        columna += dColumna;
    }

    public void colocarEn(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    /** Gira 90° en sentido horario dentro de su matriz: la celda (f, c) pasa a (c, n-1-f). */
    public void rotarHorario() {
        int n = forma.length;
        boolean[][] girada = new boolean[n][n];
        for (int f = 0; f < n; f++) {
            for (int c = 0; c < n; c++) {
                girada[c][n - 1 - f] = forma[f][c];
            }
        }
        forma = girada;
    }

    /** Girar a la izquierda es girar tres veces a la derecha. */
    public void rotarAntihorario() {
        for (int i = 0; i < 3; i++) {
            rotarHorario();
        }
    }

    /**
     * Columnas que se prueban, en orden, si la pieza girada choca: primero sin
     * moverla y luego una columna a cada lado. PiezaI la redefine.
     *
     * @return desplazamientos de columna
     */
    public int[] desplazamientosDeGiro() {
        return new int[] {0, 1, -1};
    }
}
