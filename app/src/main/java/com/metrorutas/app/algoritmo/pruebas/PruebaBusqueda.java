package com.metrorutas.app.algoritmo.pruebas;

import com.metrorutas.app.algoritmo.Busqueda;
import com.metrorutas.app.algoritmo.Nodo;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;


/*
* Esta prueba no tiene en cuenta el filtro "evitar transbordo" pues se implementó antes de añadir el filtro.
*/
public class PruebaBusqueda {

    private static void ejecutarPrueba(Busqueda metro, String titulo, String origen, String destino, String franja, String perfil, boolean lluvia) {
        System.out.println("\n==========================================");
        System.out.println(titulo);
        System.out.println("==========================================");

        List<Nodo> ruta = metro.busqueda(origen, destino, franja, perfil, lluvia, false);
        if (ruta == null || ruta.isEmpty()) {
            System.out.println("Resultado: null (ruta no disponible o datos inválidos)");
            return;
        }

        int parada = 1;
        for (int i = 0; i < ruta.size(); i++) {
            Nodo actual = ruta.get(i);
            if (i > 0 && actual.getNodo().equals(ruta.get(i - 1).getNodo())) {
                System.out.println("   >>> TRANSBORDO en " + actual.getNodo() + " hacia " + actual.getLinea());
            } else {
                System.out.println(parada + ". " + actual);
                parada++;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String carpeta = "app/src/main/assets/datos/";
        Busqueda metro = new Busqueda(
                new FileInputStream(carpeta + "andenes.csv"),
                new FileInputStream(carpeta + "escenarios_transbordo.csv"),
                new FileInputStream(carpeta + "tramos.csv"),
                new FileInputStream(carpeta + "estaciones.csv"));

        ejecutarPrueba(metro, "1. LÍNEA DIRECTA (L1 completa)",
                "TALLERES", "EXPOSICION", "PUNTA", "NORMAL", false);

        ejecutarPrueba(metro, "2A. SENDERO -> HOSPITAL METROPOLITANO (Sin lluvia)",
                "SENDERO", "HOSPITAL_METROPOLITANO", "PUNTA", "NORMAL", false);
        ejecutarPrueba(metro, "2B. SENDERO -> HOSPITAL METROPOLITANO (Con lluvia)",
                "SENDERO", "HOSPITAL_METROPOLITANO", "PUNTA", "NORMAL", true);

        ejecutarPrueba(metro, "3A. ALAMEDA -> FÉLIX U. GÓMEZ (Perfil Normal)",
                "ALAMEDA", "FELIX_U_GOMEZ", "PUNTA", "NORMAL", false);
        ejecutarPrueba(metro, "3B. ALAMEDA -> FÉLIX U. GÓMEZ (Movilidad Reducida)",
                "ALAMEDA", "FELIX_U_GOMEZ", "PUNTA", "MOVILIDAD_REDUCIDA", false);

        ejecutarPrueba(metro, "4A. SALIDA DESDE CUAUHTÉMOC (Sin lluvia)",
                "CUAUHTEMOC", "SANTA_LUCIA", "PUNTA", "NORMAL", false);
        ejecutarPrueba(metro, "4B. SALIDA DESDE CUAUHTÉMOC (Con lluvia)",
                "CUAUHTEMOC", "SANTA_LUCIA", "PUNTA", "NORMAL", true);

        ejecutarPrueba(metro, "5A. MISMO ORIGEN Y DESTINO",
                "CUAUHTEMOC", "CUAUHTEMOC", "VALLE", "NORMAL", false);
        ejecutarPrueba(metro, "5B. ESTACIÓN INEXISTENTE",
                "TALLERES", "ESTACION_FALSA", "VALLE", "NORMAL", false);
    }
}
