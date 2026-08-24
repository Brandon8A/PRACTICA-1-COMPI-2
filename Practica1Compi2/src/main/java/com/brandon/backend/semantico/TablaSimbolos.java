/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.semantico;

import com.brandon.backend.tabla.Simbolo;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author brandon
 */
public class TablaSimbolos {
    private final TablaSimbolos padre;
    private final Map<String, Simbolo> tabla = new HashMap<>();
    private final String nombreAmbito;

    public TablaSimbolos(TablaSimbolos padre, String nombreAmbito) {
        this.padre = padre;
        this.nombreAmbito = nombreAmbito;
    }

    public boolean insertar(Simbolo sym) {
        if (tabla.containsKey(sym.getId())) return false; // Error: Ya existe en el ámbito local
        tabla.put(sym.getId(), sym);
        return true;
    }

    public Simbolo buscar(String id) {
        if (tabla.containsKey(id)) return tabla.get(id);
        if (padre != null) return padre.buscar(id);
        return null;
    }

    public String getNombreAmbito() { return nombreAmbito; }
    public Map<String, Simbolo> getTablaLocal() { return tabla; }
}
