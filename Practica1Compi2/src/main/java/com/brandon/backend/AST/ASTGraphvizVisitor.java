/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.AST;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 *
 * @author brandon
 */
public class ASTGraphvizVisitor {

    private final StringBuilder dot;
    private final Map<NodoAST, String> ids;
    private int contador;

    public ASTGraphvizVisitor() {
        dot = new StringBuilder();
        ids = new IdentityHashMap<>();
        contador = 0;
    }

    /**
     * Genera todo el documento DOT.
     */
    public String generar(NodoAST raiz) {

        dot.setLength(0);
        ids.clear();
        contador = 0;

        dot.append("digraph AST {\n");
        dot.append("    rankdir=TB;\n");
        dot.append("    node [shape=box, fontname=\"Arial\"];\n");

        if (raiz != null) {
            recorrer(raiz);
        }

        dot.append("}\n");

        return dot.toString();
    }

    private void recorrer(NodoAST nodo) {

        if (nodo == null) {
            return;
        }

        String id = obtenerId(nodo);

        String etiqueta = construirEtiqueta(nodo);

        dot.append("    ")
                .append(id)
                .append(" [label=\"")
                .append(escape(etiqueta))
                .append("\"];\n");

        for (NodoAST hijo : nodo.getHijos()) {

            String idHijo = obtenerId(hijo);

            recorrer(hijo);

            dot.append("    ")
                    .append(id)
                    .append(" -> ")
                    .append(idHijo)
                    .append(";\n");
        }
    }

    private String obtenerId(NodoAST nodo) {

        String id = ids.get(nodo);

        if (id == null) {
            id = "n" + contador++;
            ids.put(nodo, id);
        }

        return id;
    }

    private String construirEtiqueta(NodoAST nodo) {

        StringBuilder resultado = new StringBuilder();

        resultado.append(nodo.getTipo());

        switch (nodo.getTipo()) {

            case IDENTIFICADOR:
            case LITERAL:
            case PALABRA_RESERVADA:
            case SIMBOLO:

                if (nodo.getTextoOriginal() != null
                        && !nodo.getTextoOriginal().isEmpty()) {

                    resultado.append("\\n");
                    resultado.append(nodo.getTextoOriginal());
                }

                break;

            default:

                if (nodo.getNombre() != null
                        && !nodo.getNombre().isEmpty()
                        && !nodo.getNombre().equals(
                                nodo.getTipo().toString())) {

                    resultado.append("\\n");
                    resultado.append(nodo.getNombre());
                }

                break;
        }

        return resultado.toString();
    }

    /**
     * Escapa caracteres especiales para DOT.
     *
     * IMPORTANTE:
     * No escapamos nuevamente la contradiagonal utilizada
     * para los saltos de línea de Graphviz.
     */
    private String escape(String texto) {

        if (texto == null) {
            return "";
        }

        return texto
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
}
