package tetris.pruebas;

import tetris.modelo.GeneradorPiezas;
import tetris.modelo.Pieza;
import tetris.modelo.TipoPieza;

/**
 * Generador que repite una secuencia conocida. Redefine los métodos de
 * GeneradorPiezas (polimorfismo): Juego lo usa sin saber que es otro.
 */
class GeneradorFijo extends GeneradorPiezas {

    private final TipoPieza[] secuencia;
    private int indice;

    GeneradorFijo(TipoPieza... secuencia) {
        this.secuencia = secuencia;
    }

    @Override
    public Pieza siguiente() {
        TipoPieza tipo = secuencia[indice % secuencia.length];
        indice++;
        return tipo.crearPieza();
    }

    @Override
    public TipoPieza verSiguiente() {
        return secuencia[indice % secuencia.length];
    }
}
