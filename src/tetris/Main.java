package tetris;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Scanner;
import tetris.consola.Consola;
import tetris.modelo.GeneradorPiezas;
import tetris.modelo.Juego;
import tetris.modelo.Tablero;
import tetris.persistencia.ArchivoRecords;
import tetris.persistencia.TablaRecords;

/**
 * Punto de entrada: arma las piezas del programa y empieza la partida.
 * Uso: {@code java -cp out tetris.Main}, o con una semilla fija (misma
 * secuencia de piezas siempre): {@code java -cp out tetris.Main 7}.
 */
public final class Main {

    /**
     * Arranca el juego.
     *
     * @param args opcional: la semilla de las piezas
     */
    public static void main(String[] args) {
        TablaRecords records = new TablaRecords(new ArchivoRecords(Paths.get("records.txt")));
        try {
            records.cargar();
        } catch (IOException e) {
            System.out.println("No se pudieron leer los records; la tabla empieza vacia.");
        }
        Juego juego = new Juego(new Tablero(), crearGenerador(args));
        // try-with-resources: el Scanner se cierra solo al salir del bloque.
        try (Scanner entrada = new Scanner(System.in)) {
            new Consola(juego, records, entrada, System.out).jugar();
        }
    }

    private static GeneradorPiezas crearGenerador(String[] args) {
        if (args.length == 0) {
            return new GeneradorPiezas();
        }
        try {
            return new GeneradorPiezas(Long.parseLong(args[0]));
        } catch (NumberFormatException e) {
            System.out.println("La semilla debe ser un numero entero; se usara una al azar.");
            return new GeneradorPiezas();
        }
    }
}
