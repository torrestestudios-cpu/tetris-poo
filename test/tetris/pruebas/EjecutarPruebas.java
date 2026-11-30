package tetris.pruebas;

/** Ejecuta todos los casos de prueba y termina con código 1 si alguno falla. */
public class EjecutarPruebas {

    public static void main(String[] args) {
        RegistroPruebas registro = new RegistroPruebas();
        PruebasPiezas.ejecutar(registro);
        PruebasTablero.ejecutar(registro);
        PruebasJuego.ejecutar(registro);
        PruebasRecords.ejecutar(registro);
        registro.imprimirResumen();
        if (registro.getFallidas() > 0) {
            System.exit(1);
        }
    }
}
