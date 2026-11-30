package tetris.persistencia;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Los 10 mejores récords, de mejor a peor. Recibe el repositorio por el
 * constructor, así no sabe si guarda en un archivo o en memoria.
 */
public class TablaRecords {

    /** Cuántos récords guarda la tabla. */
    public static final int MAXIMO = 10;

    private final RepositorioRecords repositorio;
    private final List<ResultadoPartida> resultados = new ArrayList<>();

    public TablaRecords(RepositorioRecords repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Lee los récords guardados y se queda con los 10 mejores.
     *
     * @throws IOException si no se pudo leer
     */
    public void cargar() throws IOException {
        resultados.clear();
        resultados.addAll(repositorio.cargar());
        ordenarYRecortar();
    }

    /**
     * Los récords en orden, sin permitir cambiarlos desde afuera.
     *
     * @return vista de solo lectura de la tabla
     */
    public List<ResultadoPartida> getResultados() {
        return Collections.unmodifiableList(resultados);
    }

    /**
     * Dice si unos puntos entrarían en la tabla.
     *
     * @param puntos puntos de la partida que terminó
     * @return true si son más de 0 y la tabla no está llena o superan al décimo
     */
    public boolean califica(int puntos) {
        return puntos > 0 && (resultados.size() < MAXIMO
                || puntos > resultados.get(MAXIMO - 1).getPuntos());
    }

    /**
     * Agrega un récord en su lugar, deja los 10 mejores y guarda.
     *
     * @param nuevo el récord
     * @throws IOException si no se pudo guardar
     */
    public void agregar(ResultadoPartida nuevo) throws IOException {
        resultados.add(nuevo);
        ordenarYRecortar();
        repositorio.guardar(resultados);
    }

    private void ordenarYRecortar() {
        Collections.sort(resultados);
        while (resultados.size() > MAXIMO) {
            resultados.remove(resultados.size() - 1);
        }
    }
}
