package tetris.consola;

/**
 * El jugador escribió una letra que no es una orden. Es comprobada
 * (Exception) porque viene de afuera del programa: el compilador obliga a
 * quien la recibe a decidir qué hacer (aquí, avisar y seguir jugando).
 */
public class ComandoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ComandoInvalidoException(char letra) {
        super("La letra '" + letra + "' no es una orden. Escribe h para ver la ayuda.");
    }
}
