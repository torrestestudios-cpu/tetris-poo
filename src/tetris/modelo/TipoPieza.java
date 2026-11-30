package tetris.modelo;

/**
 * Los siete tetrominós. {@link #crearPieza()} es una fábrica (patrón Factory
 * Method): es el único lugar del programa que conoce las siete subclases.
 */
public enum TipoPieza {
    I, O, T, S, Z, J, L;

    /**
     * Crea una pieza nueva de este tipo, en su orientación inicial y en (0, 0).
     *
     * @return una pieza de la subclase que corresponde
     */
    public Pieza crearPieza() {
        switch (this) {
            case I: return new PiezaI();
            case O: return new PiezaO();
            case T: return new PiezaT();
            case S: return new PiezaS();
            case Z: return new PiezaZ();
            case J: return new PiezaJ();
            default: return new PiezaL();
        }
    }
}
