package tetris.modelo;

/** La I: cuatro bloques en línea, en una matriz de 4 x 4. */
public final class PiezaI extends Pieza {

    public PiezaI() {
        super(TipoPieza.I,
                "....",
                "####",
                "....",
                "....");
    }

    /** Por su largo, la I puede necesitar correrse hasta dos columnas para girar junto a una pared. */
    @Override
    public int[] desplazamientosDeGiro() {
        return new int[] {0, 1, -1, 2, -2};
    }
}
