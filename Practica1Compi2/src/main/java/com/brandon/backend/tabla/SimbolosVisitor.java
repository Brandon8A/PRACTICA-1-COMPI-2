/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.tabla;

import com.brandon.CodexLatinusBaseVisitor;
import com.brandon.CodexLatinusParser;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author brandon
 */
public class SimbolosVisitor extends CodexLatinusBaseVisitor<Void> {

    private final List<Simbolo> tablaSimbolos = new ArrayList<>();
    private String ambitoActual = "Global";

    public List<Simbolo> getTablaSimbolos() {
        return tablaSimbolos;
    }

    @Override
    public Void visitDeclaracionPrimitiva(CodexLatinusParser.DeclaracionPrimitivaContext ctx) {
        CodexLatinusParser.DeclaracionDatoPrimitivoContext primitivo = ctx.declaracionDatoPrimitivo();
        String id = primitivo.ID().getText();
        String tipo = primitivo.tipoDato().getText();
        int linea = primitivo.getStart().getLine();

        this.tablaSimbolos.add(new Simbolo(id, tipo, "Variable primitiva", ambitoActual, linea));
        return super.visitDeclaracionPrimitiva(ctx);
    }

    @Override
    public Void visitDeclaracionParaArreglo(CodexLatinusParser.DeclaracionParaArregloContext ctx) {

        CodexLatinusParser.DeclaracionArregloContext arreglo = ctx.declaracionArreglo();
        String id = arreglo.ID().getText();
        String tipo = arreglo.tipoArreglo().getText() + "[]";
        int linea = arreglo.getStart().getLine();

        tablaSimbolos.add(new Simbolo(id, tipo, "Arreglo", ambitoActual, linea));
        return super.visitDeclaracionParaArreglo(ctx);
    }

    @Override
    public Void visitDeclaracionEstructura(CodexLatinusParser.DeclaracionEstructuraContext ctx) {

        CodexLatinusParser.DeclaracionStructuraContext struct = ctx.declaracionStructura();
        String nombreStruct = struct.ID().getText();
        int linea = struct.getStart().getLine();

        // 1. Registrar la estructura base en el ámbito actual
        tablaSimbolos.add(new Simbolo(nombreStruct, "structura", "Estructura", ambitoActual, linea));

        // 2. Cambiar el ámbito al nombre de la estructura para registrar sus atributos
        String ambitoAnterior = ambitoActual;
        ambitoActual = "Estructura: " + nombreStruct;//Asignando nuevo ambito, que es el nombre de la estructura

        // 3. Recorrer la lista de variables internas osea los atributos
        for (CodexLatinusParser.VariableContext varCtx : struct.variable()) {
            visitVariableAtributo(varCtx);//Funicon auxiliar que recorre las variabels que fueron definidas en la estructura
        }

        // 4. Restaurar el ámbito anterior
        ambitoActual = ambitoAnterior;
        return null;
    }

    /**
     * Metodo que se encarga de recorrer todas las variables definidas en algun
     * tipo de dato que maneje variables dentro de este
     *
     * @param ctx
     */
    private void visitVariableAtributo(CodexLatinusParser.VariableContext ctx) {

        if (ctx instanceof CodexLatinusParser.VariablePrimitivaContext primitiva) {

            String id = primitiva.ID().getText();
            String tipo = primitiva.tipoDato().getText();
            int linea = primitiva.getStart().getLine();

            tablaSimbolos.add(
                    new Simbolo(
                            id,
                            tipo,
                            "Atributo",
                            ambitoActual,
                            linea
                    )
            );

        } else if (ctx instanceof CodexLatinusParser.VariablePersonalizadaContext personalizada) {

            String id = personalizada.ID(0).getText();
            String tipo = "series<" + personalizada.ID(1).getText() + ">";
            int linea = personalizada.getStart().getLine();

            tablaSimbolos.add(
                    new Simbolo(
                            id,
                            tipo,
                            "Atributo Arreglo",
                            ambitoActual,
                            linea
                    )
            );
        }
    }

    @Override
    public Void visitCreacionEstructura(CodexLatinusParser.CreacionEstructuraContext ctx) {
        // Regla: creacionStructura # creacionEstructura
        CodexLatinusParser.CreacionStructuraContext struct = ctx.creacionStructura();

        // esto mi_personaje : Persona
        String idObjeto = struct.ID(0).getText();
        String tipoStruct = struct.ID(1).getText();
        int linea = struct.getStart().getLine();

        // Registrar la instancia en la tabla
        tablaSimbolos.add(new Simbolo(idObjeto, tipoStruct, "Objeto Instanciado", ambitoActual, linea));

        return super.visitCreacionEstructura(ctx);
    }

    // FUNCIONES (ACTIO Y RATIO)
    @Override
    public Void visitFuncionActio(CodexLatinusParser.FuncionActioContext ctx) {
        // Regla: funcionSinRetorno # funcionActio
        CodexLatinusParser.FuncionSinRetornoContext func = ctx.funcionSinRetorno();
        String idFuncion = func.ID().getText();
        int linea = func.getStart().getLine();

        tablaSimbolos.add(new Simbolo(idFuncion, "void", "Función (Actio)", ambitoActual, linea));

        // Gestión de ámbito
        String ambitoAnterior = ambitoActual;
        ambitoActual = "Función: " + idFuncion;

        // Registrar parámetros como variables locales de la función
        if (func.parametros() != null) {
            extraerParametros(func.parametros());
        }

        visitChildren(ctx); // Recorrer instrucciones internas

        ambitoActual = ambitoAnterior; // Restaurar ámbito
        return null;
    }

    @Override
    public Void visitFuncionRatio(CodexLatinusParser.FuncionRatioContext ctx) {
        // Regla: funcionConRetorno # funcionRatio
        CodexLatinusParser.FuncionConRetornoContext func = ctx.funcionConRetorno();
        String idFuncion = func.ID().getText();
        String tipoRetorno = func.tipoDato().getText();
        int linea = func.getStart().getLine();

        tablaSimbolos.add(new Simbolo(idFuncion, tipoRetorno, "Función (Ratio)", ambitoActual, linea));

        // Gestión de ámbito
        String ambitoAnterior = ambitoActual;
        ambitoActual = "Función: " + idFuncion;

        if (func.parametros() != null) {
            extraerParametros(func.parametros());
        }

        visitChildren(ctx); // Recorrer instrucciones internas

        ambitoActual = ambitoAnterior; // Restaurar ámbito
        return null;
    }

    // Helper para procesar parámetros de funciones
    private void extraerParametros(CodexLatinusParser.ParametrosContext ctx) {

        for (CodexLatinusParser.VariableContext var : ctx.variable()) {

            String id;
            String tipo;
            int linea = var.getStart().getLine();

            if (var instanceof CodexLatinusParser.VariablePrimitivaContext primitiva) {

                id = primitiva.ID().getText();
                tipo = primitiva.tipoDato().getText();

            } else if (var instanceof CodexLatinusParser.VariablePersonalizadaContext personalizada) {

                id = personalizada.ID(0).getText();
                tipo = personalizada.ID(1).getText();

            } else {
                continue;
            }

            tablaSimbolos.add(
                    new Simbolo(
                            id,
                            tipo,
                            "Parámetro",
                            ambitoActual,
                            linea
                    )
            );
        }
    }
}
