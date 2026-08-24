/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.simulador;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author brandon
 */
public class PasoSimulacion {
    private int numeroPaso;
    private List<String> elementosPila; // Elementos ordenados de abajo hacia arriba
    private String accion;             
    private String logDetalle;          

    public PasoSimulacion(int numeroPaso, List<String> elementosPila, String accion, String logDetalle) {
        this.numeroPaso = numeroPaso;
        this.elementosPila = new ArrayList<>(elementosPila);
        this.accion = accion;
        this.logDetalle = logDetalle;
    }

    public int getNumeroPaso() { return numeroPaso; }
    public List<String> getElementosPila() { return elementosPila; }
    public String getAccion() { return accion; }
    public String getLogDetalle() { return logDetalle; }
}
