package tetris.modelo;

/**
 * Se intentó usar una celda fuera del tablero o fijar una pieza donde no
 * cabe. Es no comprobada (RuntimeException) porque es un error de
 * programación: si se revisa antes con puedeColocar(), nunca ocurre.
 */
public class PosicionInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PosicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
