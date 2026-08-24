/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.errores;

/**
 *
 * @author brandon
 */
public class ErrorAnalisis {
    private final String tipo;
    private final int linea;
    private final int columna;
    private final String mensaje;

    public ErrorAnalisis(String tipo, int linea, int columna, String mensaje) {
        this.tipo = tipo;
        this.linea = linea;
        this.columna = columna;
        this.mensaje = mensaje;
    }

    public Object[] Fila() {
        return new Object[]{
            tipo,
            linea,
            columna,
            mensaje
        };
    }
}
