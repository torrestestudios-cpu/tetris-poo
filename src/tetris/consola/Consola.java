package tetris.consola;

import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Scanner;
import tetris.modelo.Juego;
import tetris.modelo.TipoPieza;
import tetris.persistencia.ResultadoPartida;
import tetris.persistencia.TablaRecords;

/**
 * Partida por turnos en la consola: dibuja el tablero, lee una línea y la
 * convierte en órdenes para el juego. El tiempo solo pasa con Enter. Al
 * terminar, si los puntos entran en la tabla, pide el nombre y guarda el
 * récord.
 *
 * <p>Los mensajes no llevan tildes para que se lean bien en cualquier consola.</p>
 */
public class Consola {

    private final Juego juego;
    private final TablaRecords records;
    private final Scanner entrada;
    private final PrintStream salida;

    /**
     * Prepara la partida.
     *
     * @param juego   la partida
     * @param records tabla de récords
     * @param entrada de dónde se leen las órdenes
     * @param salida  dónde se dibuja
     */
    public Consola(Juego juego, TablaRecords records, Scanner entrada, PrintStream salida) {
        this.juego = juego;
        this.records = records;
        this.entrada = entrada;
        this.salida = salida;
    }

    /** Bucle de juego: dibujar, leer una orden y actualizar, hasta el fin o hasta que el jugador escriba q. */
    public void jugar() {
        salida.println(ayuda());
        while (!juego.estaTerminado()) {
            salida.println(dibujar());
            salida.print("> ");
            if (!entrada.hasNextLine()) {
                break;   // se acabó la entrada (Ctrl+D o un archivo redirigido)
            }
            String linea = entrada.nextLine().trim().toLowerCase();
            if (linea.equals("q")) {
                break;
            } else if (linea.equals("h")) {
                salida.println(ayuda());
            } else {
                try {
                    ejecutar(linea);
                } catch (ComandoInvalidoException e) {
                    salida.println(e.getMessage());
                }
            }
        }
        terminar();
    }

    /**
     * Ejecuta una línea, una letra por orden: "aaw" mueve dos veces a la
     * izquierda y gira. Una línea vacía (solo Enter) deja pasar el tiempo.
     *
     * @param linea lo que escribió el jugador, en minúsculas
     * @throws ComandoInvalidoException en la primera letra que no es una orden;
     *         las letras anteriores ya se ejecutaron
     */
    public void ejecutar(String linea) throws ComandoInvalidoException {
        if (linea.isEmpty()) {
            juego.bajar();
        }
        for (char letra : linea.toCharArray()) {
            switch (letra) {
                case 'a': juego.moverIzquierda(); break;
                case 'd': juego.moverDerecha(); break;
                case 'w': juego.rotarHorario(); break;
                case 'e': juego.rotarAntihorario(); break;
                case 'x': juego.caidaRapida(); break;
                default: throw new ComandoInvalidoException(letra);
            }
        }
    }

    /**
     * Dibuja el tablero con la pieza que cae ('@') y, al lado, los puntos y la
     * pieza que sigue. Usa StringBuilder porque concatenar String dentro de un
     * bucle crea un objeto nuevo en cada vuelta.
     *
     * @return el dibujo, varias líneas de texto
     */
    public String dibujar() {
        char[][] lienzo = new char[juego.getFilas()][juego.getColumnas()];
        for (int f = 0; f < lienzo.length; f++) {
            for (int c = 0; c < lienzo[f].length; c++) {
                TipoPieza bloque = juego.getCelda(f, c);
                lienzo[f][c] = (bloque == null) ? '.' : bloque.name().charAt(0);
            }
        }
        for (int[] celda : juego.getCeldasPiezaActual()) {
            lienzo[celda[0]][celda[1]] = '@';
        }
        String[] panel = {
            "Puntos: " + juego.getPuntos(),
            "Lineas: " + juego.getLineas(),
            "Nivel:  " + juego.getNivel(),
            "Sigue:  " + juego.getSiguiente()
        };
        String borde = "+" + "-".repeat(2 * lienzo[0].length + 1) + "+";
        StringBuilder texto = new StringBuilder(borde).append('\n');
        for (int f = 0; f < lienzo.length; f++) {
            texto.append('|');
            for (char c : lienzo[f]) {
                texto.append(' ').append(c);
            }
            texto.append(" |");
            if (f < panel.length) {
                texto.append("   ").append(panel[f]);
            }
            texto.append('\n');
        }
        return texto.append(borde).toString();
    }

    private static String ayuda() {
        return "TETRIS (consola, por turnos)\n"
                + "  a = izquierda       d = derecha\n"
                + "  w = girar horario   e = girar antihorario\n"
                + "  x = caida rapida    Enter = bajar 1 fila\n"
                + "  h = ayuda           q = salir\n"
                + "Puedes encadenar letras: \"aaw\" mueve dos veces a la izquierda y gira.";
    }

    /** Muestra el resultado y, si los puntos entran en la tabla, guarda el récord. */
    private void terminar() {
        salida.println(dibujar());
        salida.println(juego.estaTerminado() ? "FIN DE LA PARTIDA" : "Partida interrumpida");
        salida.println("Puntos: " + juego.getPuntos() + " | Lineas: " + juego.getLineas());
        if (juego.estaTerminado() && records.califica(juego.getPuntos())) {
            String nombre = pedirNombre();
            if (nombre != null) {
                try {
                    records.agregar(new ResultadoPartida(nombre, juego.getPuntos(), LocalDateTime.now()));
                } catch (IOException e) {
                    salida.println("No se pudo guardar el record: " + e.getMessage());
                }
            }
        }
        salida.println("MEJORES PUNTAJES");
        for (ResultadoPartida r : records.getResultados()) {
            salida.println("  " + r);
        }
    }

    /** Pide el nombre hasta que sea válido; null si se acabó la entrada. */
    private String pedirNombre() {
        while (true) {
            salida.print("Nuevo record. Tu nombre (1 a 12 caracteres, sin ';'): ");
            if (!entrada.hasNextLine()) {
                return null;
            }
            String nombre = entrada.nextLine();
            if (ResultadoPartida.esNombreValido(nombre)) {
                return nombre;
            }
            salida.println("Nombre no valido.");
        }
    }
}
