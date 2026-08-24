/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.semantico;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author brandon
 */
public class TablaSimbolos {
    private final Map<String, TipoDato> simbolos = new HashMap<>();

    public boolean existe(String nombre) {
        return simbolos.containsKey(nombre);
    }

    public void declarar(String nombre, TipoDato tipo) {
        simbolos.put(nombre, tipo);
    }

    public TipoDato obtener(String nombre) {
        return simbolos.get(nombre);
    }
}
