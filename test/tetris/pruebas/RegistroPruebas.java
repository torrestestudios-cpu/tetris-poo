package tetris.pruebas;

import java.util.ArrayList;
import java.util.List;

/**
 * Ejecuta los casos de prueba, cuenta los resultados y los imprime. Cada caso
 * corre dentro de un try-catch: si lanza una excepción, cuenta como fallido y
 * los demás siguen corriendo.
 */
public class RegistroPruebas {

    /** Un caso de prueba: devuelve true si pasa. */
    public interface Caso {
        /**
         * Ejecuta el caso.
         *
         * @return true si pasa
         * @throws Exception si algo falla dentro del caso (cuenta como falla)
         */
        boolean probar() throws Exception;
    }

    private int aprobadas;
    private int fallidas;
    private final List<String> idsFallidos = new ArrayList<>();

    public void seccion(String titulo) {
        System.out.println();
        System.out.println("== " + titulo + " ==");
    }

    /**
     * Ejecuta un caso y anota el resultado.
     *
     * @param id          identificador (CP-P01, ...)
     * @param descripcion qué se prueba
     * @param caso        el caso
     */
    public void registrar(String id, String descripcion, Caso caso) {
        boolean paso;
        String detalle = "";
        try {
            paso = caso.probar();
        } catch (Exception e) {
            paso = false;
            detalle = "   -> lanzo " + e;
        }
        if (paso) {
            aprobadas++;
        } else {
            fallidas++;
            idsFallidos.add(id);
        }
        System.out.println((paso ? "[OK]    " : "[FALLA] ") + id + "  " + descripcion + detalle);
    }

    public int getFallidas() {
        return fallidas;
    }

    public void imprimirResumen() {
        System.out.println();
        System.out.println("Total: " + (aprobadas + fallidas) + " casos | aprobados: "
                + aprobadas + " | fallidos: " + fallidas);
        if (!idsFallidos.isEmpty()) {
            System.out.println("Fallaron: " + String.join(", ", idsFallidos));
        }
    }
}
