/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.tabla;

/**
 *
 * @author brandon
 */
public class Simbolo {
    private String id;
    private String tipo;
    private String categoria;
    private String ambito;
    private int linea;

    public Simbolo(String id, String tipo, String categoria, String ambito, int linea) {
        this.id = id;
        this.tipo = tipo;
        this.categoria = categoria;
        this.ambito = ambito;
        this.linea = linea;
    }
    
    public Simbolo(String id, String tipo, String categoria, int linea) {
        this.id = id;
        this.tipo = tipo;
        this.categoria = categoria;
        this.linea = linea;
    }
    
    public Object[] Fila() {
        return new Object[]{id, tipo, categoria, ambito, linea};
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getAmbito() {
        return ambito;
    }

    public void setAmbito(String ambito) {
        this.ambito = ambito;
    }

    public int getLinea() {
        return linea;
    }

    public void setLinea(int linea) {
        this.linea = linea;
    }
    
    
}
