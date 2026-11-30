package tetris.modelo;

/**
 * Reglas de una partida: mueve y gira la pieza que cae, la fija cuando ya no
 * puede bajar, borra líneas, suma puntos y detecta el fin.
 *
 * <p>Cada acción sigue el mismo patrón: se hace el cambio y, si la pieza ya
 * no cabe en el tablero, se deshace. Juego no imprime nada: la consola solo
 * le da órdenes y le hace consultas.</p>
 */
public class Juego {

    /** Puntos por borrar 0, 1, 2, 3 o 4 líneas a la vez; se multiplican por el nivel. */
    private static final int[] PUNTOS_POR_LINEAS = {0, 100, 300, 500, 800};

    private final Tablero tablero;
    private final GeneradorPiezas generador;
    private Pieza actual;
    private int puntos;
    private int lineas;
    private int nivel = 1;
    private boolean terminado;

    /**
     * Partida en un tablero de 20 x 10 con las piezas de esa semilla.
     *
     * @param semilla semilla del generador de piezas
     */
    public Juego(long semilla) {
        this(new Tablero(), new GeneradorPiezas(semilla));
    }

    /**
     * Partida con el tablero y el generador dados (las pruebas pasan los suyos).
     *
     * @param tablero   tablero de juego
     * @param generador de dónde salen las piezas
     */
    public Juego(Tablero tablero, GeneradorPiezas generador) {
        this.tablero = tablero;
        this.generador = generador;
        aparecer();
    }

    // Acciones: devuelven false si no se pudo (o si la partida ya terminó).

    public boolean moverIzquierda() {
        return mover(0, -1);
    }

    public boolean moverDerecha() {
        return mover(0, 1);
    }

    public boolean rotarHorario() {
        return girar(true);
    }

    public boolean rotarAntihorario() {
        return girar(false);
    }

    /**
     * Baja la pieza una fila; si ya no puede bajar, la fija y sale la siguiente.
     *
     * @return true si bajó
     */
    public boolean bajar() {
        if (mover(1, 0)) {
            return true;
        }
        if (!terminado) {
            fijarPieza();
        }
        return false;
    }

    /** Suelta la pieza hasta el fondo y la fija. */
    public void caidaRapida() {
        while (bajar()) {
            // baja fila por fila; la última llamada a bajar() la fija
        }
    }

    // Consultas para la consola: muestran el tablero sin entregarlo.

    public TipoPieza getCelda(int fila, int columna) {
        return tablero.getCelda(fila, columna);
    }

    public int getFilas() {
        return tablero.getFilas();
    }

    public int getColumnas() {
        return tablero.getColumnas();
    }

    /**
     * Las celdas de la pieza que cae.
     *
     * @return 4 pares {fila, columna}, o ninguno si la partida terminó
     */
    public int[][] getCeldasPiezaActual() {
        return terminado ? new int[0][] : actual.getCeldas();
    }

    public TipoPieza getSiguiente() {
        return generador.verSiguiente();
    }

    public int getPuntos() {
        return puntos;
    }

    public int getLineas() {
        return lineas;
    }

    public int getNivel() {
        return nivel;
    }

    public boolean estaTerminado() {
        return terminado;
    }

    private boolean mover(int dFila, int dColumna) {
        if (terminado) {
            return false;
        }
        actual.mover(dFila, dColumna);
        if (tablero.puedeColocar(actual)) {
            return true;
        }
        actual.mover(-dFila, -dColumna);   // no cabe: se deshace
        return false;
    }

    /** Gira; si choca, prueba correr la pieza de columna; si nada sirve, deshace el giro. */
    private boolean girar(boolean horario) {
        if (terminado) {
            return false;
        }
        girarPieza(horario);
        for (int dc : actual.desplazamientosDeGiro()) {
            actual.mover(0, dc);
            if (tablero.puedeColocar(actual)) {
                return true;
            }
            actual.mover(0, -dc);
        }
        girarPieza(!horario);
        return false;
    }

    private void girarPieza(boolean horario) {
        if (horario) {
            actual.rotarHorario();
        } else {
            actual.rotarAntihorario();
        }
    }

    /** Fija la pieza, borra líneas, suma puntos con el nivel vigente y saca la siguiente. */
    private void fijarPieza() {
        tablero.fijar(actual);
        int borradas = tablero.limpiarLineas();
        puntos += PUNTOS_POR_LINEAS[borradas] * nivel;
        lineas += borradas;
        nivel = 1 + lineas / 10;
        aparecer();
    }

    /** Pone la siguiente pieza arriba y al centro; si no cabe, la partida termina. */
    private void aparecer() {
        actual = generador.siguiente();
        actual.colocarEn(0, (tablero.getColumnas() - actual.getTamano()) / 2);
        terminado = !tablero.puedeColocar(actual);
    }
}
