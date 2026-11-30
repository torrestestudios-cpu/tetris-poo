package tetris.persistencia;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Un récord: quién jugó, cuántos puntos hizo y cuándo. Es inmutable (campos
 * final, sin métodos set). Implementa Comparable para que Collections.sort
 * deje primero los mejores.
 */
public final class ResultadoPartida implements Comparable<ResultadoPartida> {

    /** Formato de la fecha en el archivo y en pantalla (año primero). */
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String nombre;
    private final int puntos;
    private final LocalDateTime fecha;

    /**
     * Crea un récord y valida sus datos.
     *
     * @param nombre nombre del jugador (ver {@link #esNombreValido(String)})
     * @param puntos puntos (0 o más)
     * @param fecha  fecha y hora de la partida
     * @throws IllegalArgumentException si el nombre no es válido o los puntos son negativos
     */
    public ResultadoPartida(String nombre, int puntos, LocalDateTime fecha) {
        if (!esNombreValido(nombre) || puntos < 0) {
            throw new IllegalArgumentException("Record no valido: " + nombre + ", " + puntos);
        }
        this.nombre = nombre.trim();
        this.puntos = puntos;
        this.fecha = fecha;
    }

    /**
     * Un nombre es válido si tiene de 1 a 12 caracteres y no contiene ';',
     * que es el separador del archivo.
     *
     * @param nombre texto que escribió el jugador (puede ser null)
     * @return true si se puede usar
     */
    public static boolean esNombreValido(String nombre) {
        return nombre != null && !nombre.trim().isEmpty()
                && nombre.trim().length() <= 12 && !nombre.contains(";");
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    /** Más puntos primero; a igualdad de puntos, el más antiguo (quien lo logró primero). */
    @Override
    public int compareTo(ResultadoPartida otro) {
        if (puntos != otro.puntos) {
            return Integer.compare(otro.puntos, puntos);
        }
        return fecha.compareTo(otro.fecha);
    }

    @Override
    public String toString() {
        return nombre + " - " + puntos + " puntos (" + fecha.format(FORMATO_FECHA) + ")";
    }
}
