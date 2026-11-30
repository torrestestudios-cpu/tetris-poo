package tetris.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda los récords en un archivo de texto UTF-8, uno por línea:
 * {@code Ana;12400;2026-11-20 18:42}. Si el archivo no existe, todavía no hay
 * récords; una línea dañada se salta sin perder las demás.
 */
public class ArchivoRecords implements RepositorioRecords {

    private final Path archivo;

    public ArchivoRecords(Path archivo) {
        this.archivo = archivo;
    }

    @Override
    public List<ResultadoPartida> cargar() throws IOException {
        List<ResultadoPartida> resultados = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return resultados;   // la primera vez aún no hay récords
        }
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                try {
                    resultados.add(desdeLinea(linea));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    // línea dañada: se salta y se siguen leyendo las demás
                }
            }
        }
        return resultados;
    }

    @Override
    public void guardar(List<ResultadoPartida> resultados) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            for (ResultadoPartida r : resultados) {
                escritor.write(r.getNombre() + ";" + r.getPuntos() + ";"
                        + r.getFecha().format(ResultadoPartida.FORMATO_FECHA));
                escritor.newLine();
            }
        }
    }

    /**
     * Convierte una línea del archivo en un récord.
     *
     * @throws IllegalArgumentException si no tiene 3 campos o un dato no es válido
     *         (NumberFormatException también es una IllegalArgumentException)
     * @throws DateTimeParseException si la fecha no tiene el formato esperado
     */
    private static ResultadoPartida desdeLinea(String linea) {
        String[] campos = linea.split(";");
        if (campos.length != 3) {
            throw new IllegalArgumentException("Se esperaban 3 campos: " + linea);
        }
        return new ResultadoPartida(campos[0], Integer.parseInt(campos[1].trim()),
                LocalDateTime.parse(campos[2].trim(), ResultadoPartida.FORMATO_FECHA));
    }
}
