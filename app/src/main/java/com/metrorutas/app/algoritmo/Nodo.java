package com.metrorutas.app.algoritmo;

import java.util.Objects;

public class Nodo {
    String nodo;
    String linea;

    Nodo (String nodo, String linea) {
        this.nodo = nodo;
        this.linea = linea;
    }

    public String getNodo() {
        return nodo;
    }

    public String getLinea() {
        return linea;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Nodo otro = (Nodo) o;
        return Objects.equals(this.nodo, otro.nodo) && Objects.equals(this.linea, otro.linea);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nodo, linea);
    }

    @Override
    public String toString() {
        return nodo + " (" + linea + ")";
    }
}