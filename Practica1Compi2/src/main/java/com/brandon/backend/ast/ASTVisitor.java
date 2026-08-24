/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.ast;

import com.brandon.CodexLatinusBaseVisitor;
import com.brandon.CodexLatinusParser;
import org.antlr.v4.runtime.tree.ParseTree;

/**
 *
 * @author brandon
 */
public class ASTVisitor extends CodexLatinusBaseVisitor<String>{
    
    private final StringBuilder dot = new StringBuilder();
    private int contadorNodos = 0;

    public String getDotString(ParseTree tree) {
        dot.setLength(0);
        contadorNodos = 0;

        dot.append("digraph AST {\n");
        dot.append("    node [shape=box, style=filled, fillcolor=\"#E3F2FD\", fontname=\"Arial\", fontsize=10];\n");
        dot.append("    edge [fontname=\"Arial\", fontsize=8];\n");

        visit(tree);

        dot.append("}\n");
        return dot.toString();
    }

    private String crearNodo(String etiqueta) {
        String idNodo = "node" + (contadorNodos++);
        String etiquetaLimpia = etiqueta.replace("\"", "\\\"").replace("\n", " ");
        dot.append("    ").append(idNodo)
           .append(" [label=\"").append(etiquetaLimpia).append("\"];\n");
        return idNodo;
    }

    private void agregarArista(String padre, String hijo) {
        if (padre != null && hijo != null) {
            dot.append("    ").append(padre).append(" -> ").append(hijo).append(";\n");
        }
    }

    @Override
    public String visitPrograma(CodexLatinusParser.ProgramaContext ctx) {
        String idPadre = crearNodo("Programa");
        for (int i = 0; i < ctx.getChildCount(); i++) {
            String idHijo = visit(ctx.getChild(i));
            agregarArista(idPadre, idHijo);
        }
        return idPadre;
    }

    @Override
    public String visitDeclaracionPrimitiva(CodexLatinusParser.DeclaracionPrimitivaContext ctx) {
        String idPadre = crearNodo("Declaración Primitiva");
        String idChild = crearNodo(ctx.declaracionDatoPrimitivo().ID().getText() + " : " + ctx.declaracionDatoPrimitivo().tipoDato().getText());
        agregarArista(idPadre, idChild);
        return idPadre;
    }

    @Override
    public String visitDeclaracionParaArreglo(CodexLatinusParser.DeclaracionParaArregloContext ctx) {
        String idPadre = crearNodo("Declaración Arreglo");
        String idChild = crearNodo(ctx.declaracionArreglo().ID().getText() + "[]");
        agregarArista(idPadre, idChild);
        return idPadre;
    }

    @Override
    public String visitDeclaracionEstructura(CodexLatinusParser.DeclaracionEstructuraContext ctx) {
        String idPadre = crearNodo("Struct: " + ctx.declaracionStructura().ID().getText());
        return idPadre;
    }

    @Override
    public String visitFuncionActio(CodexLatinusParser.FuncionActioContext ctx) {
        String idPadre = crearNodo("Actio: " + ctx.funcionSinRetorno().ID().getText());
        return idPadre;
    }

    @Override
    public String visitFuncionRatio(CodexLatinusParser.FuncionRatioContext ctx) {
        String idPadre = crearNodo("Ratio: " + ctx.funcionConRetorno().ID().getText() + " (" + ctx.funcionConRetorno().tipoDato().getText() + ")");
        return idPadre;
    }

    // Proceso genérico para el resto de reglas no especificadas
    @Override
    public String visitChildren(org.antlr.v4.runtime.tree.RuleNode node) {
        String nombreRegla = CodexLatinusParser.ruleNames[node.getRuleContext().getRuleIndex()];
        String idPadre = crearNodo(nombreRegla);

        for (int i = 0; i < node.getChildCount(); i++) {
            ParseTree child = node.getChild(i);
            String idHijo = visit(child);
            agregarArista(idPadre, idHijo);
        }
        return idPadre;
    }

    @Override
    public String visitTerminal(org.antlr.v4.runtime.tree.TerminalNode node) {
        String texto = node.getText().trim();
        if (texto.isEmpty() || texto.equals(";") || texto.equals("{") || texto.equals("}")) {
            return null; // Omitir puntuación superflua en el gráfico
        }
        String idHoja = crearNodo("'" + texto + "'");
        dot.append("    ").append(idHoja).append(" [fillcolor=\"#FFF9C4\"];\n"); // Color amarillo para hojas
        return idHoja;
    }
}
