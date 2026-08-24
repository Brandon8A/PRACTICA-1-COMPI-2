/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.AST;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author brandon
 */
public class NodoAST {
    private final TipoNodo tipo;
    private final String nombre;
    private final String valor;

    /**
     * Texto original del nodo.
     * Es especialmente importante para terminales y tokens.
     */
    private final String textoOriginal;

    /**
     * Número de línea de origen.
     */
    private final int linea;

    /**
     * Columna de origen.
     */
    private final int columna;

    /**
     * Tipo de token ANTLR.
     */
    private final int tipoToken;

    private final List<NodoAST> hijos;

    public NodoAST(
            TipoNodo tipo,
            String nombre,
            String valor,
            String textoOriginal,
            int linea,
            int columna,
            int tipoToken) {

        this.tipo = tipo;
        this.nombre = nombre;
        this.valor = valor;
        this.textoOriginal = textoOriginal;
        this.linea = linea;
        this.columna = columna;
        this.tipoToken = tipoToken;

        this.hijos = new ArrayList<>();
    }

    public NodoAST(TipoNodo tipo, String nombre) {
        this(tipo, nombre, null, null, -1, -1, -1);
    }

    public static NodoAST regla(TipoNodo tipo, String nombre) {
        return new NodoAST(tipo, nombre);
    }

    public static NodoAST hoja(
            TipoNodo tipo,
            String texto,
            int linea,
            int columna,
            int tipoToken) {

        return new NodoAST(
                tipo,
                texto,
                texto,
                texto,
                linea,
                columna,
                tipoToken
        );
    }

    public void agregarHijo(NodoAST hijo) {
        if (hijo != null) {
            hijos.add(hijo);
        }
    }

    public void agregarHijos(List<NodoAST> nuevosHijos) {
        if (nuevosHijos != null) {
            for (NodoAST hijo : nuevosHijos) {
                agregarHijo(hijo);
            }
        }
    }

    public TipoNodo getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getValor() {
        return valor;
    }

    public String getTextoOriginal() {
        return textoOriginal;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }

    public int getTipoToken() {
        return tipoToken;
    }

    public List<NodoAST> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    public boolean esHoja() {
        return hijos.isEmpty();
    }

    @Override
    public String toString() {
        if (valor != null && !valor.equals(nombre)) {
            return tipo + "(" + nombre + ", " + valor + ")";
        }

        return tipo + "(" + nombre + ")";
    }
}
