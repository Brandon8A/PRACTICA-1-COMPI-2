/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.errores;

import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

/**
 *
 * @author brandon
 */
public class ManejadorErrores extends BaseErrorListener{
    
    private final List<ErrorSintactico> listaErrores = new ArrayList<>();
    private final String tipoError; // "Léxico" o "Sintáctico"

    public ManejadorErrores(String tipoError) {
        this.tipoError = tipoError;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object offendingSymbol,
                            int line,
                            int charPositionInLine,
                            String msg,
                            RecognitionException e) {

        // Traducir o formatear mensajes nativos de ANTLR para mejor legibilidad
        String mensajeFormateado = traducirMensaje(msg);
        
        listaErrores.add(new ErrorSintactico(
                tipoError,
                line,
                charPositionInLine + 1,
                mensajeFormateado
        ));
    }

    public List<ErrorSintactico> getListaErrores() {
        return listaErrores;
    }

    public boolean tieneErrores() {
        return !listaErrores.isEmpty();
    }

    public void limpiarErrores() {
        listaErrores.clear();
    }

    private String traducirMensaje(String msgOriginal) {
        if (msgOriginal.contains("token recognition error at")) {
            return "Carácter no reconocido: " + msgOriginal.substring(msgOriginal.indexOf("'"));
        }
        if (msgOriginal.contains("mismatched input")) {
            return "Entrada no esperada: " + msgOriginal.replace("mismatched input", "se encontró");
        }
        if (msgOriginal.contains("no viable alternative at input")) {
            return "Estructura sintáctica inválida cerca de: " + msgOriginal.replace("no viable alternative at input", "");
        }
        if (msgOriginal.contains("missing")) {
            return "Falta elemento sintáctico: " + msgOriginal.replace("missing", "se esperaba");
        }
        return msgOriginal;
    }
}
