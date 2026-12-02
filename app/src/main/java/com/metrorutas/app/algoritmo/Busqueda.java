package com.metrorutas.app.algoritmo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Busqueda {

    /* Esta clase nos sirve para crear un monticulo que almacene un nodo y su valor f asociado, puediendo sacar en cada iteracion del algoritmo
    el nodo con f menor */
    private static class Pareja implements Comparable<Pareja> {
        Nodo nodo;
        double f;
        Pareja(Nodo nodo, double f) {
            this.nodo = nodo;
            this.f = f;
        }
        /* Lo necesita java para saber que compara, y como elegir que elemento de la cola saca primero
        (queremos que sea el f mas bajo) */
        @Override
        public int compareTo(Pareja p) {
            return Double.compare(f, p.f);
        }
    }

    //Tiempo de parada del metro en cada anden, es el mismo para todos las paradas
    private static final double TIEMPO_PARADA = 25; // segundos
    private static final double V_MAX = 22.2222; // m/s
    private static final double PEN_FRACCION_EXPUESTA = 0.4;
    private static final double PEN_TRANSBORDOS = 1800;
    private static final double TIEMPO_MEDIO_PUNTA = 122;
    private static final double TIEMPO_MEDIO_VALLE = 174;
    private static final double TIEMPO_MEDIO_NOCHE = 360;

    //Grafo del metro
    private Map<Nodo,List<Arista>> mapa = new HashMap<>();
    /* Mapa para obtener el nodo con el id, este mapa da varios nodos para el caso de los transbordos, en el que hay varios nodos por parada (uno por linea) */
    private Map<String,Set<Nodo>> nodos = new HashMap<>();
    //Set que almacena los id de las estaciones que tienen transbordo
    private Set<String> transbordos = new HashSet<>();
    //Mapa de los datos de los transbordos, este mapa se usa para calcular el peso de la arista entre dos andenes iguales pero de distinta linea
    private Map<String, Double> datosTransbordos = new HashMap<>();
    //Mapa de coordenadas por estacion
    private Map<String, Coordenadas> coordenadas = new HashMap<>();
    //Lista acumulada con los tiempos a cada parada en el trayecto
    private List<Double> tiemposTrayectos = new ArrayList<>();

    //Segundos acumulados desde la salida hasta cada nodo de la última ruta calculada (mismo orden que la ruta)
    public List<Double> getTiemposTrayectos() {
        return tiemposTrayectos;
    }

    public Busqueda(InputStream andenes, InputStream escenarios, InputStream tramos, InputStream estaciones) {
        cargarNodosGrafo(andenes);
        cargarDatosTransbordos(escenarios);
        cargarAristasGrafo(tramos);
        cargarAristasTransbordos();
        cargarCoordenadas(estaciones);
    }

    /**
     * Agrega dos aristas, una en cada direccion, anadiendo el tiempo de via y la fraccion expuesta a los atributos de la arista
     */
    private void agregarArista(Nodo a, Nodo b, double tiempo, double fraccionExpuesta) {
        //Obtiene la lista actual del nodo, si no existe la crea. Luego anade la nueva arista a la lista
        List<Arista> aux = mapa.get(a);
        if (aux == null) aux = new ArrayList<>();
        aux.add(new Arista(b, tiempo, fraccionExpuesta));
        mapa.put(a, aux);

        aux = mapa.get(b);
        if (aux == null) aux = new ArrayList<>();
        aux.add(new Arista(a, tiempo, fraccionExpuesta));
        mapa.put(b, aux);
    }


    /**
     * Agrega dos aristas, una en cada direccion
     */
    private void agregarAristaTransbordo(Nodo a, Nodo b) {
        //Obtiene la lista actual del nodo, si no existe la crea. Luego anade la nueva arista a la lista
        List<Arista> aux = mapa.get(a);
        if (aux == null) aux = new ArrayList<>();
        aux.add(new Arista(b));
        mapa.put(a, aux);

        aux = mapa.get(b);
        if (aux == null) aux = new ArrayList<>();
        aux.add(new Arista(a));
        mapa.put(b, aux);
    }

    private void cargarDatosTransbordos (InputStream archivo) {
        try (BufferedReader bf = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {

            // Leemos y descartamos la primera linea (la cabecera)
            String linea = bf.readLine();

            // Recorremos el resto de lineas hasta el final del archivo
            while ((linea = bf.readLine()) != null) {
                if (linea.isBlank()) continue;

                // Separamos la linea por comas
                String[] partes = linea.split(",");

                /*id_estacion + linea_origen + linea_destino + franja + perfil + lluvia
                '|' entre linea origen y linea destino permite que no haya fallos con las posibles combinaciones de lineas
                Por ejemplo 11 + 2 = 1 + 12 -> 11|2 1|12, en vez de 112 112 */
                String claveTransbordo = partes[1] + partes[2] + "|" + partes[3] + partes[4] + partes[5] + partes[6];
                datosTransbordos.put(claveTransbordo, Double.parseDouble(partes[8]));

                transbordos.add(partes[1]);
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }
    }

    private void cargarNodosGrafo(InputStream archivo) {
        try (BufferedReader bf = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {

            // Leemos y descartamos la primera linea (la cabecera)
            String linea = bf.readLine();

            // Recorremos el resto de lineas hasta el final del archivo
            while ((linea = bf.readLine()) != null) {
                if (linea.isBlank()) continue;

                // Separamos la linea por comas
                String[] partes = linea.split(",");

                String id_nodo = partes[2];
                String lineaMetro = partes[1];

                Nodo nodo = new Nodo(id_nodo, lineaMetro);

                //Si ya estaba en nodos, significa que este anden ha salido en otra linea, y por tanto estamos ante un transbordo
                Set<Nodo> nodosTransbordo = nodos.get(id_nodo);
                if (nodosTransbordo != null){
                    nodosTransbordo.add(nodo);
                }
                else {
                    nodosTransbordo = new HashSet<>();
                    nodosTransbordo.add(nodo);
                    nodos.put(id_nodo, nodosTransbordo);
                }

                List<Arista> list = new ArrayList<>();
                mapa.put(nodo, list);

            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }
    }

    private void cargarAristasGrafo(InputStream archivo) {
        try (BufferedReader bf = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {

            // Leemos y descartamos la primera linea (la cabecera)
            String linea = bf.readLine();

            // Recorremos el resto de lineas hasta el final del archivo
            while ((linea = bf.readLine()) != null) {
                if (linea.isBlank()) continue;

                // Separamos la linea por comas
                String[] partes = linea.split(",");

                String id_nodo1 = partes[2];
                String id_nodo2 = partes[3];
                String lineaMetro = partes[1];

                Set<Nodo> nodos1 = nodos.get(id_nodo1);
                Set<Nodo> nodos2 = nodos.get(id_nodo2);

                //Tiempo de via, sin el tiempo de parada y lluvia
                Double tiempo = Double.parseDouble(partes[4]);
                Double fraccionExpuesta = Double.parseDouble(partes[6]);

                Nodo nodoOrigen = null;
                for (Nodo n : nodos1) {
                    if (n.linea.equals(lineaMetro)) nodoOrigen = n;
                }
                Nodo nodoDestino = null;

                for (Nodo n : nodos2) {
                    if (n.linea.equals(lineaMetro)) nodoDestino = n;
                }
                agregarArista(nodoOrigen, nodoDestino, tiempo, fraccionExpuesta);
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }
    }

    private void cargarAristasTransbordos() {
        for (String s : transbordos) {
            //De esta forma podemos tener en cuenta el caso de que haya un transbordo de mas de dos lineas
            List<Nodo> nodosTransbordo = new ArrayList<>(nodos.get(s));
            for (int i = 0; i < nodosTransbordo.size(); i++) {
                for (int j = i + 1; j < nodosTransbordo.size(); j++) {
                    agregarAristaTransbordo(nodosTransbordo.get(i), nodosTransbordo.get(j));
                }
            }
        }
    }

    private void cargarCoordenadas(InputStream archivo){
        try (BufferedReader bf = new BufferedReader(new InputStreamReader(archivo, StandardCharsets.UTF_8))) {
            // Leemos y descartamos la primera línea (la cabecera)
            String linea = bf.readLine();

            // Recorremos el resto de líneas hasta el final del archivo
            while ((linea = bf.readLine()) != null) {
                if (linea.isBlank()) continue; // Por si hay alguna línea vacía al final

                String[] partes = linea.split(",");

                String id_nodo = partes[0];
                double lat = Double.parseDouble(partes[1]);
                double lon = Double.parseDouble(partes[2]);

                // Metemos todo junto en el mapa
                coordenadas.put(id_nodo, new Coordenadas(lat, lon));
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }
    }

    private double getH (String nodo, String nodoDestino) {
        Coordenadas c1 = coordenadas.get(nodo);
        Coordenadas c2 = coordenadas.get(nodoDestino);
        if (c1 == null || c2 == null) {
            return 0.0;
        }
        return distanciaHaversine(c1.lat, c1.lon, c2.lat, c2.lon) / V_MAX;
    }

    /** Calcula la distancia entre dos puntos geograficos en metros usando la formula de Haversine
     */
    private double distanciaHaversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radio de la tierra en km
        // Convertir coordenadas a radianes
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        //Calculo del semiverso del angulo
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        // Calculo del angulo central
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        // Calculo de la distancia final en metros
        double distance = R * c * 1000;

        return distance;
    }


    private Double peso (Nodo nodoOrigen, Nodo nodoDestino, Arista arista, String franja, String perfil, boolean lluvia, boolean ignorarTransbordos) {
        if (arista.esTransbordo) {
            String clave;
            if (lluvia) {
                clave = nodoOrigen.nodo + nodoOrigen.linea + "|" + nodoDestino.linea + franja + perfil + "SI";
            } else {
                clave = nodoOrigen.nodo + nodoOrigen.linea + "|" + nodoDestino.linea + franja + perfil + "NO";
            }
            double res = datosTransbordos.get(clave);
            if (franja.equals("PUNTA")) {
                res += TIEMPO_MEDIO_PUNTA;
            } else if (franja.equals("VALLE")) {
                res += TIEMPO_MEDIO_VALLE;
            } else {
                res += TIEMPO_MEDIO_NOCHE;
            }
            if (ignorarTransbordos) res += PEN_TRANSBORDOS;
            return res;
        } else {
            if (lluvia) {
                return arista.tiempo * (1 + PEN_FRACCION_EXPUESTA * arista.fraccionExpuesta) + TIEMPO_PARADA;
            }
            return arista.tiempo + TIEMPO_PARADA;
        }
    }



    /**
     * Calcula el camino optimo entre dos estaciones del grafo utilizando el algoritmo A*
     * @param nodoInicial Estacion inicio del trayecto
     * @param nodoDestino Estacion final del trayecto
     * @param franja Puede tomar los valores PUNTA, VALLE y NOCHE
     * @param perfil Puede tomar los valores NORMAL, EQUIPAJE y MOVILIDAD_REDUCIDA
     * @param lluvia Indica si llueve
     * @param ignorarTransbordos Indica si se quiere evitar los transbordos en la medida de lo posible
     * @return Devuelve una lista con el camino optimo, o null si no se ha encontrado o ha habido algun error
     */
    public List<Nodo> busqueda (String nodoInicial, String nodoDestino, String franja, String perfil, boolean lluvia, boolean ignorarTransbordos) {
        tiemposTrayectos = new ArrayList<>();
        if (nodoInicial == null || nodoDestino == null) {
            System.err.println("Hay que elegir una estacion inicial y final");
            return null;
        }
        if (!nodos.containsKey(nodoDestino)) {
            System.err.println("No existe el destino del trayecto");
            return null;
        } else if (!nodos.containsKey(nodoInicial)) {
            System.err.println("No existe el comienzo del trayecto");
            return null;
        }
        if (nodoInicial.equals(nodoDestino)) {
            System.err.println("El comienzo del trayecto y el destino son el mismo");
            return null;
        }

        //Valor g para el nodo x
        Map<Nodo, Double> g = new HashMap<>();

        /*Si un nodo tiene un valor obsoleto o esta en cerrada se ignora. Cada pareja tiene un nodo y su valor f.
        Siempre devuelve el nodo con la f mas baja (Es un monticulo)*/
        PriorityQueue<Pareja> abierta = new PriorityQueue<>();

        //Set de nodos ya desarrollados
        Set<Nodo> cerrada = new HashSet<>();

        /* Devuelve el padre del nodo (sirve para reconstruir el camino)
        Si el padre es null significa que ese nodo es el inicial */
        Map<Nodo, Nodo> padre = new HashMap<>();

        //Lista con el camino optimo
        List<Nodo> res = new ArrayList<>();

        //Nodo que estamos desarrollando
        Nodo nodoActual = null;

        //Es posible que el nodo inical tenga varias linea disponibles
        Set<Nodo> nodosIniciales = nodos.get(nodoInicial);
        for (Nodo n : nodosIniciales) {
            g.put(n, (double) 0);
            padre.put(n, null);
            abierta.add(new Pareja(n, getH(nodoInicial, nodoDestino)));
        }
        boolean found = false;

        while (!found && !abierta.isEmpty()) {
            //Sacamos el siguiente nodo con f mas baja en abierta
            nodoActual = abierta.poll().nodo;

            if (nodoActual.nodo.equals(nodoDestino)) {
                found = true;
                continue;
            }
            /* Si el nodo esta en cerrada significa que la pareja de abierta es obsoleta
            y que ya hemos expandido ese nodo (al actualizar g para un nodo, este se vuelve a anadir a abierta,
            pudiendo haber varias parejas del mismo nodo en el monticulo, cada una con una f distinta) */
            if (cerrada.contains(nodoActual)) continue;

            cerrada.add(nodoActual);

            List<Arista> hijos = mapa.get(nodoActual);
            if (hijos == null) continue;
            //Recorremos las aristas del nodo actual
            for (Arista aristaHijo : hijos) {
                Nodo nodoHijo = aristaHijo.nodoDestino;

                /* Suponemos que h es consistente y todo nodo en cerrada tiene su g mas pequena posible.
                por lo que no nos interesa actualizar ese nodo */
                if (cerrada.contains(nodoHijo)) continue;
                //Calculamos la g para el hijo si vamos a el desde el nodo actual
                double gHijo = peso(nodoActual, nodoHijo, aristaHijo, franja, perfil, lluvia, ignorarTransbordos) + g.get(nodoActual);
                //Tambien calculamos f = g + h
                double fHijo = gHijo + getH(nodoHijo.nodo, nodoDestino);

                //Si la nueva g es menor actualizamos
                Double gAnteriorHijo = g.get(nodoHijo);
                if (gAnteriorHijo == null || gAnteriorHijo > gHijo) {
                    //Actualizamos valor
                    g.put(nodoHijo, gHijo);
                    //Anadimos nueva entrada en abierta (puede haber mas de una, las anteriores pasan a ser obsoletas)
                    abierta.add(new Pareja(nodoHijo, fHijo));
                    //Actualizamos/anadimos el padre para reconstruir correctamente el camino
                    padre.put(nodoHijo, nodoActual);
                }
            }
        }
        if (!found) return null;
        //Recorremos el camino hacia atras (la lista queda invertida)
        while (nodoActual != null) {
            res.add(nodoActual);
            nodoActual = padre.get(nodoActual);
        }
        /* Damos la vuelta a la lista (Collections.reverse funciona en cualquier version de Android;
        List.reversed() solo existe desde Android 15 y cerraria la app en moviles mas antiguos) */
        Collections.reverse(res);

        //Ahora calculamos los tiempos acumulados del trayecto, guardandolo en un atributo global
        Nodo nodoAnterior = null;
        double t;
        if (franja.equals("PUNTA")) {
            t = TIEMPO_MEDIO_PUNTA;
        } else if (franja.equals("VALLE")) {
            t = TIEMPO_MEDIO_VALLE;
        } else {
            t = TIEMPO_MEDIO_NOCHE;
        }
        nodoActual = null;
        for (int i = 0; i < res.size(); i++) {
            nodoActual = res.get(i);
            if (nodoAnterior != null) {
                Arista arista = null;
                List<Arista> listaAristas = mapa.get(nodoAnterior);
                for (Arista a : listaAristas) {
                    if (a.nodoDestino.equals(nodoActual)) {
                        arista = a;
                        break;
                    }
                }
                if (arista == null) {
                    System.err.println("Error al calcular el tiempo del trayecto");
                    tiemposTrayectos = new ArrayList<>();
                    return null;
                }
                /* Asi volvemos a calcular los tiempos en el caso de haber tomado un transbordo. Esto es necesario en el caso
                ignorarTransbordos = true, los transbordos reciben una penalizacion artificial PEN_TRANSBORDOS*/
                Double aux = peso(nodoAnterior, nodoActual, arista, franja, perfil, lluvia, false);
                if (aux == null) {
                    System.err.println("Error al calcular un peso entre dos estaciones al calcular el tiempo");
                    tiemposTrayectos = new ArrayList<>();
                    return null;
                }
                t += aux;
            }
            tiemposTrayectos.add(t);
            nodoAnterior = nodoActual;
        }
        return res;
    }
}