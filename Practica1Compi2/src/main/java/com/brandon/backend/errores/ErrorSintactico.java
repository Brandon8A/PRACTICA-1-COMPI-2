/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.errores;

/**
 *
 * @author brandon
 */
public class ErrorSintactico {
    private String tipo;
    private int linea;
    private int columna;
    private String motivo;

    public ErrorSintactico(String tipo, int linea, int columna, String motivo) {
        this.tipo = tipo;
        this.linea = linea;
        this.columna = columna;
        this.motivo = motivo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getLinea() {
        return linea;
    }

    public void setLinea(int linea) {
        this.linea = linea;
    }

    public int getColumna() {
        return columna;
    }

    public void setColumna(int columna) {
        this.columna = columna;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
    
    
    
    //COnvirtiendo a object para agregarlos directo a la jtable
    public Object[] Fila() {
        return new Object[]{tipo, linea, columna, motivo};
    }
}
