package com.metrorutas.app.algoritmo;

public class Arista {
    Nodo nodoDestino;
    //Solo se anade si esta arista no es un transbordo (es un tramo entre andenes distintos)
    double tiempo;
    double fraccionExpuesta;
    boolean esTransbordo;

    //Consctructor para transbordos
    Arista(Nodo nodo) {
        nodoDestino = nodo;
        esTransbordo = true;
    }

    //Consctructor para tramos normales
    Arista(Nodo nodo, double tiempo, double fraccionExpuesta) {
        nodoDestino = nodo;
        this.tiempo = tiempo;
        this.fraccionExpuesta = fraccionExpuesta;
        esTransbordo = false;
    }
}