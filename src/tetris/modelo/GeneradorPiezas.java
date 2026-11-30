package tetris.modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * Entrega las piezas con una "bolsa de 7": se barajan los siete tipos y se
 * entregan en ese orden; cuando la bolsa se vacía, se baraja otra. Así cada
 * tipo aparece una vez cada siete piezas.
 */
public class GeneradorPiezas {

    private final Queue<TipoPieza> cola = new LinkedList<>();
    private final Random aleatorio;

    /** Piezas al azar. */
    public GeneradorPiezas() {
        this.aleatorio = new Random();
    }

    /**
     * Con la misma semilla sale siempre la misma secuencia de piezas (sirve
     * para las pruebas y para la demostración).
     *
     * @param semilla semilla del generador de números al azar
     */
    public GeneradorPiezas(long semilla) {
        this.aleatorio = new Random(semilla);
    }

    /**
     * Saca la siguiente pieza de la cola.
     *
     * @return una pieza nueva, en (0, 0)
     */
    public Pieza siguiente() {
        llenarSiHaceFalta();
        return cola.poll().crearPieza();
    }

    /**
     * Mira la pieza que saldrá después, sin sacarla (vista previa).
     *
     * @return su tipo
     */
    public TipoPieza verSiguiente() {
        llenarSiHaceFalta();
        return cola.peek();
    }

    private void llenarSiHaceFalta() {
        if (cola.isEmpty()) {
            List<TipoPieza> bolsa = new ArrayList<>(Arrays.asList(TipoPieza.values()));
            Collections.shuffle(bolsa, aleatorio);
            cola.addAll(bolsa);
        }
    }
}
