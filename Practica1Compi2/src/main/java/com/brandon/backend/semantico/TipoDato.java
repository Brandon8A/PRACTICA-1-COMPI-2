/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.brandon.backend.semantico;

/**
 *
 * @author brandon
 */
public enum TipoDato {
    //'instanciando' tipo de dato, indicando su nivel de jerarquia
    TEXTUM(5),
    DECIMALIS(4),
    NUMERUS(3),
    LITTERA(2),
    BOOL(1),
    VOID(0),
    ERROR(-1);

    private final int JERARQUIA;

    /**
     * Constructor de un enum para el tipo de dato de la gramatica de Codex latinus
     * @param jerarquia asignar el valor de jerarquia de cada dato
     */
    TipoDato(int jerarquia) {
        this.JERARQUIA = jerarquia;
    }

    public int getJerarquia() {
        return JERARQUIA;
    }
    
    //Devuelve el tipo de mayor jerarquia
    public static TipoDato mayor(TipoDato a, TipoDato b) {

        if (a == ERROR || b == ERROR) {
            return ERROR;
        }

        return a.JERARQUIA >= b.JERARQUIA ? a : b;
    }

    public boolean esNumerico() {
        return this == NUMERUS
                || this == DECIMALIS
                || this == LITTERA;
    }

    public boolean esBooleano() {
        return this == BOOL;
    }

    public boolean esTextum() {
        return this == TEXTUM;
    }
}
