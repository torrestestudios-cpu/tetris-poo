package tetris.pruebas;

import java.util.Arrays;
import tetris.modelo.Pieza;
import tetris.modelo.TipoPieza;

/** Casos del módulo de piezas. */
final class PruebasPiezas {

    private PruebasPiezas() {
    }

    static void ejecutar(RegistroPruebas r) {
        r.seccion("Piezas");
        r.registrar("CP-P01", "Cada tipo crea su subclase, con 4 bloques", PruebasPiezas::cpP01);
        r.registrar("CP-P02", "La T girada en sentido horario apunta a la derecha", PruebasPiezas::cpP02);
        r.registrar("CP-P03", "Cuatro giros horarios devuelven cada pieza a su forma inicial", PruebasPiezas::cpP03);
        r.registrar("CP-P04", "Un giro horario y uno antihorario se anulan", PruebasPiezas::cpP04);
        r.registrar("CP-P05", "La O queda igual al girarla", PruebasPiezas::cpP05);
        r.registrar("CP-P06", "La I horizontal girada queda vertical en la columna 2 de su matriz", PruebasPiezas::cpP06);
        r.registrar("CP-P07", "getCeldas da coordenadas absolutas despues de mover", PruebasPiezas::cpP07);
        r.registrar("CP-P08", "Al girar se prueban 3 desplazamientos (la I, 5) y el primero es 0", PruebasPiezas::cpP08);
    }

    private static boolean cpP01() {
        for (TipoPieza tipo : TipoPieza.values()) {
            Pieza p = tipo.crearPieza();
            boolean bien = p.getTipo() == tipo
                    && p.getCeldas().length == Pieza.BLOQUES
                    && p.getClass().getSimpleName().equals("Pieza" + tipo.name());
            if (!bien) {
                return false;
            }
        }
        return true;
    }

    private static boolean cpP02() {
        Pieza t = TipoPieza.T.crearPieza();
        t.rotarHorario();
        return Arrays.deepEquals(t.getCeldas(), new int[][] {{0, 1}, {1, 1}, {1, 2}, {2, 1}});
    }

    private static boolean cpP03() {
        for (TipoPieza tipo : TipoPieza.values()) {
            Pieza p = tipo.crearPieza();
            int[][] antes = p.getCeldas();
            for (int i = 0; i < 4; i++) {
                p.rotarHorario();
            }
            if (!Arrays.deepEquals(antes, p.getCeldas())) {
                return false;
            }
        }
        return true;
    }

    private static boolean cpP04() {
        for (TipoPieza tipo : TipoPieza.values()) {
            Pieza p = tipo.crearPieza();
            int[][] antes = p.getCeldas();
            p.rotarHorario();
            p.rotarAntihorario();
            if (!Arrays.deepEquals(antes, p.getCeldas())) {
                return false;
            }
        }
        return true;
    }

    private static boolean cpP05() {
        Pieza o = TipoPieza.O.crearPieza();
        int[][] antes = o.getCeldas();
        o.rotarHorario();
        boolean igual = Arrays.deepEquals(antes, o.getCeldas());
        o.rotarAntihorario();
        return igual && Arrays.deepEquals(antes, o.getCeldas());
    }

    private static boolean cpP06() {
        Pieza i = TipoPieza.I.crearPieza();
        i.rotarHorario();
        return Arrays.deepEquals(i.getCeldas(), new int[][] {{0, 2}, {1, 2}, {2, 2}, {3, 2}});
    }

    private static boolean cpP07() {
        Pieza t = TipoPieza.T.crearPieza();
        t.mover(5, 3);
        return Arrays.deepEquals(t.getCeldas(), new int[][] {{5, 4}, {6, 3}, {6, 4}, {6, 5}});
    }

    private static boolean cpP08() {
        for (TipoPieza tipo : TipoPieza.values()) {
            int[] d = tipo.crearPieza().desplazamientosDeGiro();
            int esperados = (tipo == TipoPieza.I) ? 5 : 3;
            if (d.length != esperados || d[0] != 0) {
                return false;
            }
        }
        return true;
    }
}
