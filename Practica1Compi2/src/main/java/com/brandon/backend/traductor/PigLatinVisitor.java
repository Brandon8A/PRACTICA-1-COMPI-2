/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.traductor;

import com.brandon.backend.AST.NodoAST;
import com.brandon.backend.AST.TipoNodo;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author brandon
 */
public class PigLatinVisitor {
    private final StringBuilder resultado;

    /**
     * Palabras reservadas que se traducen utilizando la misma
     * regla PigLatin que los identificadores.
     */
    private static final Set<String> PALABRAS_ESPECIALES = new HashSet<>(
            Arrays.asList(
                    "FINIS",
                    "numerus",
                    "textum",
                    "decimalis",
                    "littera",
                    "esto",
                    "series",
                    "verum",
                    "falsus",
                    "structura",
                    "si",
                    "finis",
                    "aliter",
                    "dum",
                    "facere",
                    "per",
                    "actio",
                    "VARIABILES",
                    "MUNERA",
                    "MAIOR",
                    "ratio",
                    "reddere",
                    "non",
                    "bool",
                    "perge",
                    "interrumpe"
            )
    );

    public PigLatinVisitor() {
        resultado = new StringBuilder();
    }

    /**
     * Traduce el AST completo.
     */
    public String traducir(NodoAST raiz) {

        resultado.setLength(0);

        if (raiz != null) {
            recorrer(raiz);
        }

        return resultado.toString();
    }

    private void recorrer(NodoAST nodo) {

        if (nodo == null) {
            return;
        }

        if (nodo.esHoja()) {

            procesarHoja(nodo);

            return;
        }

        for (NodoAST hijo : nodo.getHijos()) {
            recorrer(hijo);
        }
    }

    private void procesarHoja(NodoAST nodo) {

        String texto = nodo.getTextoOriginal();

        if (texto == null) {
            return;
        }

        if (nodo.getTipo() == TipoNodo.SIMBOLO && "<<".equals(texto)) {
            agregarConSeparacion("%OINK_OINK");
            return;
        }

        if (nodo.getTipo() == TipoNodo.SIMBOLO && ">>".equals(texto)) {

            agregarConSeparacion("%OINK");
            return;
        }

        if (nodo.getTipo() == TipoNodo.IDENTIFICADOR || nodo.getTipo() == TipoNodo.PALABRA_RESERVADA) {
            agregarPalabra(traducirPigLatin(texto));
            return;
        }

        if (nodo.getTipo() == TipoNodo.LITERAL) {
            agregarPalabra(texto);
            return;
        }

        /*
         * Símbolos y operadores.
         */
        agregarSimbolo(texto);
    }

    private String traducirPigLatin(String palabra) {

        if (palabra == null || palabra.isEmpty()) {
            return palabra;
        }

        boolean mayusculas = palabra.equals(palabra.toUpperCase());

        String base = palabra;

        int indiceVocal = encontrarPrimeraVocal(base);

        String traducida;

        if (indiceVocal == 0) {

            traducida = base + "way";

        } else if (indiceVocal > 0) {

            traducida = base.substring(indiceVocal)
                    + base.substring(0, indiceVocal)
                    + "ay";

        } else {

            traducida = base + "ay";
        }

        if (mayusculas) {
            traducida = traducida.toUpperCase();
        }

        return traducida;
    }

    private int encontrarPrimeraVocal(String palabra) {

        for (int i = 0; i < palabra.length(); i++) {

            char c = Character.toLowerCase(
                    palabra.charAt(i)
            );

            if (c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u') {
                return i;
            }
        }

        return -1;
    }

    private void agregarPalabra(String palabra) {

        if (palabra == null || palabra.isEmpty()) {
            return;
        }

        if (necesitaEspacioAntes()) {
            resultado.append(' ');
        }

        resultado.append(palabra);
    }

    private void agregarConSeparacion(String texto) {

        if (necesitaEspacioAntes()) {
            resultado.append(' ');
        }

        resultado.append(texto);
    }

    private void agregarSimbolo(String simbolo) {

        if (simbolo == null || simbolo.isEmpty()) {
            return;
        }

        if (esSeparadorSinEspacioAntes(simbolo)) {
            eliminarEspacioFinal();
        }

        resultado.append(simbolo);

        /*
         * Después de ciertos símbolos se necesita espacio.
         */
        if (esSeparadorConEspacioDespues(simbolo)) {
            resultado.append(' ');
        }
    }

    private boolean necesitaEspacioAntes() {

        if (resultado.length() == 0) {
            return false;
        }

        char ultimo = resultado.charAt(
                resultado.length() - 1
        );

        return !Character.isWhitespace(ultimo);
    }

    private void eliminarEspacioFinal() {

        while (resultado.length() > 0
                && Character.isWhitespace(
                        resultado.charAt(resultado.length() - 1))) {

            resultado.deleteCharAt(
                    resultado.length() - 1
            );
        }
    }

    private boolean esSeparadorSinEspacioAntes(String simbolo) {

        return simbolo.equals(")")
                || simbolo.equals("]")
                || simbolo.equals("}")
                || simbolo.equals(";")
                || simbolo.equals(",")
                || simbolo.equals(":")
                || simbolo.equals(".");
    }

    private boolean esSeparadorConEspacioDespues(String simbolo) {
        return simbolo.equals(";") || simbolo.equals(",");
    }
}
