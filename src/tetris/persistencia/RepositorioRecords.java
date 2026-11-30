package tetris.persistencia;

import java.io.IOException;
import java.util.List;

/**
 * Dónde se guardan los récords (patrón DAO). {@link TablaRecords} solo conoce
 * esta interfaz: el juego usa un archivo ({@link ArchivoRecords}) y las
 * pruebas, una lista en memoria.
 */
public interface RepositorioRecords {

    /**
     * Lee todos los récords guardados.
     *
     * @return los récords (lista vacía si no hay ninguno)
     * @throws IOException si no se pudo leer
     */
    List<ResultadoPartida> cargar() throws IOException;

    /**
     * Reemplaza lo guardado por estos récords.
     *
     * @param resultados los récords, en el orden dado
     * @throws IOException si no se pudo escribir
     */
    void guardar(List<ResultadoPartida> resultados) throws IOException;
}
