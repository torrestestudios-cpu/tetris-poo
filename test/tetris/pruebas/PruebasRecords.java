package tetris.pruebas;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import tetris.persistencia.ArchivoRecords;
import tetris.persistencia.RepositorioRecords;
import tetris.persistencia.ResultadoPartida;
import tetris.persistencia.TablaRecords;

/** Casos de los récords: validación, orden, archivo y tabla. */
final class PruebasRecords {

    private PruebasRecords() {
    }

    /** Otra implementación de la interfaz: guarda en memoria y puede fallar a propósito. */
    static class RepositorioEnMemoria implements RepositorioRecords {
        private final List<ResultadoPartida> guardados = new ArrayList<>();
        private boolean fallar;

        @Override
        public List<ResultadoPartida> cargar() {
            return new ArrayList<>(guardados);
        }

        @Override
        public void guardar(List<ResultadoPartida> resultados) throws IOException {
            if (fallar) {
                throw new IOException("Disco lleno (simulado)");
            }
            guardados.clear();
            guardados.addAll(resultados);
        }
    }

    static void ejecutar(RegistroPruebas r) {
        r.seccion("Records");
        r.registrar("CP-R01", "El nombre se valida: de 1 a 12 caracteres y sin ';'", PruebasRecords::cpR01);
        r.registrar("CP-R02", "Orden: mas puntos primero; a igualdad, el mas antiguo", PruebasRecords::cpR02);
        r.registrar("CP-R03", "Guardar y volver a leer da los mismos records, con tildes y enie", PruebasRecords::cpR03);
        r.registrar("CP-R04", "Si el archivo no existe, la lista esta vacia y no hay error", PruebasRecords::cpR04);
        r.registrar("CP-R05", "Las lineas danadas se saltan y las buenas se leen", PruebasRecords::cpR05);
        r.registrar("CP-R06", "La tabla guarda solo los 10 mejores y dice si unos puntos califican", PruebasRecords::cpR06);
        r.registrar("CP-R07", "Si guardar falla, la IOException llega a quien llama", PruebasRecords::cpR07);
    }

    private static ResultadoPartida record(String nombre, int puntos, int minuto) {
        return new ResultadoPartida(nombre, puntos, LocalDateTime.of(2026, 11, 20, 18, minuto));
    }

    private static boolean cpR01() {
        return ResultadoPartida.esNombreValido("Ana")
                && ResultadoPartida.esNombreValido("  Ana Lu  ")
                && ResultadoPartida.esNombreValido("123456789012")
                && !ResultadoPartida.esNombreValido("1234567890123")
                && !ResultadoPartida.esNombreValido("   ")
                && !ResultadoPartida.esNombreValido("a;b")
                && !ResultadoPartida.esNombreValido(null);
    }

    private static boolean cpR02() {
        ResultadoPartida mejor = record("Ana", 900, 10);
        ResultadoPartida antiguo = record("Beto", 500, 5);
        ResultadoPartida nuevo = record("Ceci", 500, 30);
        List<ResultadoPartida> lista = new ArrayList<>(Arrays.asList(nuevo, antiguo, mejor));
        Collections.sort(lista);
        return lista.get(0) == mejor && lista.get(1) == antiguo && lista.get(2) == nuevo;
    }

    private static boolean cpR03() throws IOException {
        Path carpeta = Files.createTempDirectory("records");
        ArchivoRecords archivo = new ArchivoRecords(carpeta.resolve("records.txt"));
        List<ResultadoPartida> antes = Arrays.asList(record("Ñandú José", 1200, 1), record("Ana", 300, 2));
        archivo.guardar(antes);
        List<ResultadoPartida> despues = archivo.cargar();
        return despues.size() == 2 && despues.toString().equals(antes.toString());
    }

    private static boolean cpR04() throws IOException {
        Path carpeta = Files.createTempDirectory("records");
        return new ArchivoRecords(carpeta.resolve("no-existe.txt")).cargar().isEmpty();
    }

    private static boolean cpR05() throws IOException {
        Path carpeta = Files.createTempDirectory("records");
        Path ruta = carpeta.resolve("records.txt");
        Files.write(ruta, Arrays.asList(
                "Ana;500;2026-11-20 18:42",
                "sin campos",
                "Beto;muchos;2026-11-20 18:43",
                "Ceci;100;ayer",
                "",
                "Dani;300;2026-11-20 18:44"), StandardCharsets.UTF_8);
        List<ResultadoPartida> leidos = new ArchivoRecords(ruta).cargar();
        return leidos.size() == 2 && leidos.get(0).getNombre().equals("Ana")
                && leidos.get(1).getNombre().equals("Dani");
    }

    private static boolean cpR06() throws IOException {
        RepositorioEnMemoria memoria = new RepositorioEnMemoria();
        TablaRecords tabla = new TablaRecords(memoria);
        for (int i = 1; i <= 12; i++) {
            tabla.agregar(record("J" + i, 100 * i, i));
        }
        List<ResultadoPartida> top = tabla.getResultados();
        return top.size() == 10 && top.get(0).getPuntos() == 1200 && top.get(9).getPuntos() == 300
                && memoria.cargar().size() == 10
                && !tabla.califica(300) && tabla.califica(301) && !tabla.califica(0);
    }

    private static boolean cpR07() {
        RepositorioEnMemoria memoria = new RepositorioEnMemoria();
        memoria.fallar = true;
        TablaRecords tabla = new TablaRecords(memoria);
        try {
            tabla.agregar(record("Ana", 100, 1));
            return false;
        } catch (IOException e) {
            return e.getMessage().contains("Disco lleno");
        }
    }
}
