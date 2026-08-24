/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.simulador;

import com.brandon.CodexLatinusLexer;
import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

/**
 *
 * @author brandon
 */
public class SimuladorCodexLatinus {
    public static List<PasoSimulacion> generarPasos(String codigo) {
        List<PasoSimulacion> historial = new ArrayList<>();
        List<String> pila = new ArrayList<>();
        int paso = 1;

        historial.add(new PasoSimulacion(paso++, pila, "Inicio", "Estado Inicial: Pila Vacía."));

        CodexLatinusLexer lexer = new CodexLatinusLexer(CharStreams.fromString(codigo));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        List<Token> listaTokens = tokens.getTokens();

        for (Token t : listaTokens) {
            if (t.getType() == Token.EOF) break;

            String tokenText = t.getText();
            String nombreToken = lexer.getVocabulary().getSymbolicName(t.getType());

            // 1. SHIFT: Desplazar el token o palabra clave a la pila
            pila.add(tokenText);
            historial.add(new PasoSimulacion(
                paso++, 
                pila, 
                "shift " + tokenText, 
                "SHIFT: Se desplaza '" + tokenText + "' [" + nombreToken + "] a la pila."
            ));

            // 2. REDUCE: Intentar reducir el tope de la pila según las reglas de CodexLatinus
            boolean huboReduccion;
            do {
                huboReduccion = reducirCodexLatinus(pila, historial, paso);
                if (huboReduccion) paso++;
            } while (huboReduccion);
        }

        // REDUCCIONES FINALES (Al agotar tokens de entrada)
        boolean reduccionFinal;
        do {
            reduccionFinal = reducirCodexLatinus(pila, historial, paso);
            if (reduccionFinal) paso++;
        } while (reduccionFinal);

        // ACCEPT
        if (!pila.isEmpty() && (pila.contains("programa") || pila.get(0).equals("programa"))) {
            historial.add(new PasoSimulacion(paso, pila, "ACCEPT", "ACEPTACIÓN: El programa en CodexLatinus es sintácticamente válido."));
        } else {
            historial.add(new PasoSimulacion(paso, pila, "FIN", "Simulación finalizada."));
        }

        return historial;
    }

    private static boolean reducirCodexLatinus(List<String> pila, List<PasoSimulacion> historial, int paso) {
        int n = pila.size();
        if (n == 0) return false;

        String tope = pila.get(n - 1);

        // Regla: tipoDato -> NUMERUS | TEXTUM | DECIMALIS | LITTERA | BOOL
        if (tope.equals("numerus") || tope.equals("textum") || tope.equals("decimalis") || 
            tope.equals("littera") || tope.equals("bool")) {
            pila.set(n - 1, "tipoDato");
            historial.add(new PasoSimulacion(paso, pila, "reduce tipoDato->" + tope, "REDUCE: '" + tope + "' a <tipoDato>."));
            return true;
        }

        // Regla: valor -> ENTERO | CADENA | DECIMAL | CARACTER | VERUM | FALSUS
        if (tope.matches("[0-9]+") || tope.startsWith("\"") || tope.startsWith("'") || 
            tope.equals("verum") || tope.equals("falsus")) {
            pila.set(n - 1, "valor");
            historial.add(new PasoSimulacion(paso, pila, "reduce valor->" + tope, "REDUCE: '" + tope + "' a <valor>."));
            return true;
        }

        // Regla: factor -> valor
        if (tope.equals("valor")) {
            pila.set(n - 1, "factor");
            historial.add(new PasoSimulacion(paso, pila, "reduce factor->valor", "REDUCE: <valor> a <factor>."));
            return true;
        }

        // Regla: termino -> factor
        if (tope.equals("factor")) {
            pila.set(n - 1, "termino");
            historial.add(new PasoSimulacion(paso, pila, "reduce termino->factor", "REDUCE: <factor> a <termino>."));
            return true;
        }

        // Regla: exprAritmetica -> termino
        if (tope.equals("termino")) {
            // Evitar reducir si hay un operador + o - pendiente
            if (n >= 2 && (pila.get(n - 2).equals("+") || pila.get(n - 2).equals("-"))) {
                return false;
            }
            pila.set(n - 1, "exprAritmetica");
            historial.add(new PasoSimulacion(paso, pila, "reduce exprAritmetica->termino", "REDUCE: <termino> a <exprAritmetica>."));
            return true;
        }

        // Regla: exprAritmetica -> exprAritmetica (SUMA|RESTA) termino
        if (n >= 3 && pila.get(n - 3).equals("exprAritmetica") && 
           (pila.get(n - 2).equals("+") || pila.get(n - 2).equals("-")) && 
            pila.get(n - 1).equals("termino")) {
            String op = pila.get(n - 2);
            pila.remove(n - 1);
            pila.remove(n - 1);
            pila.set(n - 3, "exprAritmetica");
            historial.add(new PasoSimulacion(paso, pila, "reduce exprAritmetica", "REDUCE: exprAritmetica " + op + " termino a <exprAritmetica>."));
            return true;
        }

        // Regla: declaracionDatoPrimitivo -> ESTO ID ':' tipoDato expresion? ';'
        if (n >= 6 && pila.get(n - 6).equals("esto") && pila.get(n - 4).equals(":") && 
            pila.get(n - 3).equals("tipoDato") && pila.get(n - 1).equals(";")) {
            String id = pila.get(n - 5);
            for (int i = 0; i < 5; i++) pila.remove(pila.size() - 1);
            pila.set(pila.size() - 1, "declaracionDatoPrimitivo");
            historial.add(new PasoSimulacion(paso, pila, "reduce declaracionDatoPrimitivo", "REDUCE: Declaración de variable '" + id + "'."));
            return true;
        }

        // Regla: defPrincipal -> MAIOR MAYOR_QUE listaInstrucciones
        if (n >= 3 && pila.get(n - 3).equals("MAIOR") && pila.get(n - 2).equals(">") && pila.get(n - 1).equals("instrucciones")) {
            pila.remove(n - 1);
            pila.remove(n - 1);
            pila.set(n - 3, "defPrincipal");
            historial.add(new PasoSimulacion(paso, pila, "reduce defPrincipal", "REDUCE: Bloque principal <defPrincipal>."));
            return true;
        }

        return false;
    }
}
