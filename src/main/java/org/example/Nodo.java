package org.example;

import java.util.ArrayList;
import java.util.List;

public class Nodo {
    public String etiqueta;
    public List<Nodo> hijos;

    // Constructor para hojas
    public Nodo(String etiqueta) {
        this.etiqueta = etiqueta;
        this.hijos = new ArrayList<>();
    }

    public void addHijo(Nodo hijo) {
        this.hijos.add(hijo);
    }
}