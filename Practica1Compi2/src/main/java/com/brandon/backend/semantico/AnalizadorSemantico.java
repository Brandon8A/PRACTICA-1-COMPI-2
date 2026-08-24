/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.semantico;

import com.brandon.CodexLatinusBaseVisitor;
import com.brandon.CodexLatinusParser;
import com.brandon.backend.tabla.Simbolo;
import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.tree.ParseTreeProperty;

/**
 *
 * @author brandon
 */
public class AnalizadorSemantico extends CodexLatinusBaseVisitor<String>{
    private TablaSimbolos ambitoActual = new TablaSimbolos(null, "Global");
    private final ParseTreeProperty<String> tipos = new ParseTreeProperty<>();
    private final List<String> errores = new ArrayList<>();
    private final List<Simbolo> historialSimbolos = new ArrayList<>();

    public List<String> getErrores() { return errores; }
    public List<Simbolo> getHistorialSimbolos() { return historialSimbolos; }

    private void registrarError(int linea, int col, String mensaje) {
        errores.add("Error Semántico [" + linea + ":" + col + "]: " + mensaje);
    }

    // --- 1. DECLARACIONES ---

    @Override
    public String visitDeclaracionDatoPrimitivo(CodexLatinusParser.DeclaracionDatoPrimitivoContext ctx) {
        String id = ctx.ID().getText();
        String tipo = ctx.tipoDato().getText().toUpperCase();
        int linea = ctx.ID().getSymbol().getLine();

        Simbolo sym = new Simbolo(id, tipo, "VARIABLE", linea);
        if (!ambitoActual.insertar(sym)) {
            registrarError(linea, ctx.ID().getSymbol().getCharPositionInLine(), "La variable '" + id + "' ya ha sido declarada en el ámbito actual.");
        } else {
            historialSimbolos.add(sym);
        }

        if (ctx.expresion() != null) {
            visit(ctx.expresion());
            String tipoExpr = tipos.get(ctx.expresion());
            if (tipoExpr != null && !sonTiposCompatibles(tipo, tipoExpr)) {
                registrarError(linea, ctx.ID().getSymbol().getCharPositionInLine(), 
                    "Incompatibilidad de tipos: No se puede asignar '" + tipoExpr + "' a la variable de tipo '" + tipo + "'.");
            }
        }
        return null;
    }

    @Override
    public String visitDeclaracionArreglo(CodexLatinusParser.DeclaracionArregloContext ctx) {
        String id = ctx.ID().getText();
        String tipo = ctx.tipoDato().getText().toUpperCase();
        int linea = ctx.ID().getSymbol().getLine();

        Simbolo sym = new Simbolo(id, tipo, "ARREGLO", linea);
        if (!ambitoActual.insertar(sym)) {
            registrarError(linea, ctx.ID().getSymbol().getCharPositionInLine(), "El arreglo '" + id + "' ya existe.");
        } else {
            historialSimbolos.add(sym);
        }
        return null;
    }

    // --- 2. ÁMBITOS DE FUNCIONES ---

    @Override
    public String visitFuncionSinRetorno(CodexLatinusParser.FuncionSinRetornoContext ctx) {
        String id = ctx.ID().getText();
        int linea = ctx.ID().getSymbol().getLine();

        Simbolo fnSym = new Simbolo(id, "VOID", "FUNCION_ACTIO", linea);
        if (!ambitoActual.insertar(fnSym)) {
            registrarError(linea, ctx.ID().getSymbol().getCharPositionInLine(), "La función 'actio " + id + "' ya fue declarada.");
        } else {
            historialSimbolos.add(fnSym);
        }

        // Crear sub-ámbito para la función
        TablaSimbolos ambitoAnterior = ambitoActual;
        ambitoActual = new TablaSimbolos(ambitoAnterior, "Actio_" + id);

        visitChildren(ctx); // Procesar parámetros y cuerpo

        ambitoActual = ambitoAnterior; // Restaurar ámbito
        return null;
    }

    @Override
    public String visitFuncionConRetorno(CodexLatinusParser.FuncionConRetornoContext ctx) {
        String id = ctx.ID().getText();
        String tipoRetorno = ctx.tipoDato().getText().toUpperCase();
        int linea = ctx.ID().getSymbol().getLine();

        Simbolo fnSym = new Simbolo(id, tipoRetorno, "FUNCION_RATIO", linea);
        if (!ambitoActual.insertar(fnSym)) {
            registrarError(linea, ctx.ID().getSymbol().getCharPositionInLine(), "La función 'ratio " + id + "' ya fue declarada.");
        } else {
            historialSimbolos.add(fnSym);
        }

        TablaSimbolos ambitoAnterior = ambitoActual;
        ambitoActual = new TablaSimbolos(ambitoAnterior, "Ratio_" + id);

        visitChildren(ctx);

        ambitoActual = ambitoAnterior;
        return null;
    }

    // --- 3. REGLAS DE EXPRESIONES Y EVALUACIÓN DE TIPOS ---

    @Override
    public String visitExprAritmetica(CodexLatinusParser.ExprAritmeticaContext ctx) {
        visitChildren(ctx);
        if (ctx.getChildCount() == 1) {
            tipos.put(ctx, tipos.get(ctx.getChild(0)));
        } else if (ctx.getChildCount() == 3) { // Op: +, -
            String t1 = tipos.get(ctx.getChild(0));
            String t2 = tipos.get(ctx.getChild(2));

            if ("NUMERUS".equals(t1) && "NUMERUS".equals(t2)) tipos.put(ctx, "NUMERUS");
            else if ("DECIMALIS".equals(t1) || "DECIMALIS".equals(t2)) tipos.put(ctx, "DECIMALIS");
            else {
                registrarError(ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine(), "Operación aritmética no válida entre " + t1 + " y " + t2);
                tipos.put(ctx, "ERROR");
            }
        }
        return null;
    }

    /*
    @Override
    public String visitFactor(CodexLatinusParser.FactorContext ctx) {
        visitChildren(ctx);
        if (ctx.ID() != null) {
            String id = ctx.ID().getText();
            Simbolo sym = ambitoActual.buscar(id);
            if (sym == null) {
                registrarError(ctx.ID().getSymbol().getLine(), ctx.ID().getSymbol().getCharPositionInLine(), "La variable '" + id + "' no ha sido declarada.");
                tipos.put(ctx, "ERROR");
            } else {
                tipos.put(ctx, sym.getTipo());
            }
        } else if (ctx.valor() != null) {
            tipos.put(ctx, inferirTipoValor(ctx.valor()));
        }
        return null;
    }
*/
    // --- VALIDACIÓN DE REGISTROS ---

    private String inferirTipoValor(CodexLatinusParser.ValorContext ctx) {
        if (ctx.ENTERO() != null) return "NUMERUS";
        if (ctx.DECIMAL() != null) return "DECIMALIS";
        if (ctx.CADENA() != null) return "TEXTUM";
        if (ctx.CARACTER() != null) return "LITTERA";
        if (ctx.VERUM() != null || ctx.FALSUS() != null) return "BOOL";
        return "ERROR";
    }

    private boolean sonTiposCompatibles(String destino, String origen) {
        if (destino.equals(origen)) return true;
        if (destino.equals("DECIMALIS") && origen.equals("NUMERUS")) return true; // Cásting implícito
        return false;
    }
}
