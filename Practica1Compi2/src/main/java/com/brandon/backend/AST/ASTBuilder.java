/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.AST;

import com.brandon.CodexLatinusBaseVisitor;
import com.brandon.CodexLatinusParser;
import java.util.Locale;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

/**
 *
 * @author brandon
 */
public class ASTBuilder extends CodexLatinusBaseVisitor<NodoAST>{
    /**
     * Construye el AST completo.
     */
    public NodoAST construir(CodexLatinusParser.ProgramaContext programa) {

        if (programa == null) {
            return null;
        }

        return visit(programa);
    }

    /**
     * Programa.
     */
    @Override
    public NodoAST visitPrograma(CodexLatinusParser.ProgramaContext ctx) {

        NodoAST nodo = crearNodoContexto(
                TipoNodo.PROGRAMA,
                "programa",
                ctx
        );

        agregarHijosContexto(nodo, ctx);

        return nodo;
    }

    /**
     * Para el resto de reglas utilizamos una construcción uniforme.
     *
     * Cada regla importante recibe un TipoNodo semántico y sus terminales
     * se conservan como nodos hoja.
     */

    @Override
    protected NodoAST defaultResult() {
        return null;
    }

    @Override
    public NodoAST visitChildren(org.antlr.v4.runtime.tree.RuleNode node) {

        ParserRuleContext ctx = (ParserRuleContext) node;

        TipoNodo tipo = obtenerTipoNodo(ctx);
        String nombre = obtenerNombreRegla(ctx);

        NodoAST resultado = crearNodoContexto(
                tipo,
                nombre,
                ctx
        );

        agregarHijosContexto(resultado, ctx);

        return resultado;
    }

    /**
     * Recorre todos los hijos conservando terminales.
     */
    private void agregarHijosContexto(
            NodoAST padre,
            ParserRuleContext ctx) {

        for (int i = 0; i < ctx.getChildCount(); i++) {

            ParseTree hijo = ctx.getChild(i);

            NodoAST nodoHijo;

            if (hijo instanceof TerminalNode) {

                nodoHijo = crearNodoTerminal(
                        (TerminalNode) hijo
                );

            } else {

                nodoHijo = visit(hijo);
            }

            if (nodoHijo != null) {
                padre.agregarHijo(nodoHijo);
            }
        }
    }

    /**
     * Crea un nodo correspondiente a un contexto de parser.
     */
    private NodoAST crearNodoContexto(
            TipoNodo tipo,
            String nombre,
            ParserRuleContext ctx) {

        int linea = -1;
        int columna = -1;

        if (ctx.getStart() != null) {
            linea = ctx.getStart().getLine();
            columna = ctx.getStart().getCharPositionInLine();
        }

        return new NodoAST(
                tipo,
                nombre,
                null,
                ctx.getText(),
                linea,
                columna,
                -1
        );
    }

    /**
     * Crea una hoja para un token terminal.
     */
    private NodoAST crearNodoTerminal(TerminalNode terminal) {

        Token token = terminal.getSymbol();

        TipoNodo tipo = obtenerTipoTerminal(token);

        return NodoAST.hoja(
                tipo,
                token.getText(),
                token.getLine(),
                token.getCharPositionInLine(),
                token.getType()
        );
    }

    /**
     * Determina la categoría semántica de una regla.
     */
    private TipoNodo obtenerTipoNodo(ParserRuleContext ctx) {

        String nombre = obtenerNombreRegla(ctx);

        switch (nombre) {

            case "programa":
                return TipoNodo.PROGRAMA;

            case "declaracionVariable":
            case "declaracionPrimitiva":
                return TipoNodo.DECLARACION_VARIABLE;

            case "declaracionParaArreglo":
            case "declaracionArreglo":
                return TipoNodo.DECLARACION_ARREGLO;

            case "declaracionEstructura":
            case "declaracionStructura":
                return TipoNodo.DECLARACION_ESTRUCTURA;

            case "creacionEstructura":
            case "creacionStructura":
                return TipoNodo.CREACION_ESTRUCTURA;

            case "asignacion":
            case "asignacionVariable":
            case "asignacionFuncion":
            case "sentenciaAsignacion":
            case "cicloAsignacion":
                return TipoNodo.ASIGNACION;

            case "asignacionStructura":
                return TipoNodo.ASIGNACION_ESTRUCTURA;

            case "variable":
            case "variablePrimitiva":
            case "variablePersonalizada":
                return TipoNodo.VARIABLE;

            case "funcionActio":
            case "funcionSinRetorno":
                return TipoNodo.FUNCION_SIN_RETORNO;

            case "funcionRatio":
            case "funcionConRetorno":
                return TipoNodo.FUNCION_CON_RETORNO;

            case "llamadaFuncion":
            case "llamarFuncion":
                return TipoNodo.LLAMADA_FUNCION;

            case "argumentos":
                return TipoNodo.ARGUMENTOS;

            case "parametros":
                return TipoNodo.PARAMETRO;

            case "retorno":
                return TipoNodo.RETORNO;

            case "sentenciaCondicional":
            case "sentenciaSi":
                return TipoNodo.CONDICION;

            case "cicloMientras":
            case "cicloDum":
                return TipoNodo.CICLO_MIENTRAS;

            case "cicloHacerMientras":
            case "cicloFacereDum":
                return TipoNodo.CICLO_HACER_MIENTRAS;

            case "cicloPara":
            case "cicloPer":
                return TipoNodo.CICLO_PARA;

            case "sentenciaParaCiclo":
            case "ciclos":
                return TipoNodo.CICLO;

            case "incremento":
                return TipoNodo.INCREMENTO;

            case "instruccionContinuar":
            case "sentenciaPerge":
                return TipoNodo.CONTINUAR;

            case "instruccionRomper":
            case "sentenciaInterrumpe":
                return TipoNodo.ROMPER;

            case "sentenciaLeerConsola":
            case "leerConsola":
            case "sentenciaLeerVariable":
            case "leerGuardar":
                return TipoNodo.LECTURA;

            case "sentenciaImprimir":
            case "imprimir":
            case "valorImprimir":
                return TipoNodo.IMPRESION;

            case "expresion":
                return TipoNodo.EXPRESION;

            case "exprLogica":
                return TipoNodo.EXPRESION_LOGICA;

            case "exprRelacional":
                return TipoNodo.EXPRESION_RELACIONAL;

            case "exprAritmetica":
                return TipoNodo.EXPRESION_ARITMETICA;

            case "termino":
                return TipoNodo.TERMINO;

            case "factor":
            case "factorNegacion":
            case "factorNegativo":
            case "factorParentesis":
            case "factorValor":
            case "factorArreglo":
            case "factorFuncion":
            case "factorVariable":
                return TipoNodo.FACTOR;

            case "accesoArreglo":
                return TipoNodo.ACCESO_ARREGLO;

            case "listaValores":
                return TipoNodo.LISTA_VALORES;

            case "inicializacionArreglo":
                return TipoNodo.INICIALIZACION_ARREGLO;

            case "inicializacionStructura":
                return TipoNodo.INICIALIZACION_ESTRUCTURA;

            case "accesoAtributoStructura":
                return TipoNodo.ACCESO_ATRIBUTO;

            case "tipoDato":
                return TipoNodo.TIPO_DATO;

            case "tipoArreglo":
                return TipoNodo.TIPO_ARREGLO;

            case "valor":
                return TipoNodo.VALOR;

            default:
                return TipoNodo.REGLA;
        }
    }

    /**
     * Obtiene el nombre real de la regla ANTLR.
     */
    private String obtenerNombreRegla(ParserRuleContext ctx) {

        String nombre = ctx.getClass().getSimpleName();

        if (nombre.endsWith("Context")) {
            nombre = nombre.substring(
                    0,
                    nombre.length() - "Context".length()
            );
        }

        return nombre.substring(0, 1).toLowerCase(Locale.ROOT)
                + nombre.substring(1);
    }

    /**
     * Clasifica los terminales.
     *
     * Es importante distinguir:
     *
     * - identificadores
     * - palabras reservadas
     * - literales
     * - símbolos
     */
    private TipoNodo obtenerTipoTerminal(Token token) {

        String texto = token.getText();

        if (token.getType() == CodexLatinusParser.ID) {
            return TipoNodo.IDENTIFICADOR;
        }

        if (esPalabraReservada(token.getType())) {
            return TipoNodo.PALABRA_RESERVADA;
        }

        if (token.getType() == CodexLatinusParser.ENTERO
                || token.getType() == CodexLatinusParser.DECIMAL
                || token.getType() == CodexLatinusParser.CADENA
                || token.getType() == CodexLatinusParser.CARACTER
                || token.getType() == CodexLatinusParser.VERUM
                || token.getType() == CodexLatinusParser.FALSUS) {

            return TipoNodo.LITERAL;
        }

        return TipoNodo.SIMBOLO;
    }

    /**
     * Palabras reservadas de CodexLatinus.
     */
    private boolean esPalabraReservada(int tipo) {

        switch (tipo) {

            case CodexLatinusParser.FINIS_PRINCIPAL:
            case CodexLatinusParser.NUMERUS:
            case CodexLatinusParser.TEXTUM:
            case CodexLatinusParser.DECIMALIS:
            case CodexLatinusParser.LITTERA:
            case CodexLatinusParser.ESTO:
            case CodexLatinusParser.SERIES:
            case CodexLatinusParser.STRUCTURA:
            case CodexLatinusParser.SI:
            case CodexLatinusParser.FINIS:
            case CodexLatinusParser.ALITER:
            case CodexLatinusParser.DUM:
            case CodexLatinusParser.FACERE:
            case CodexLatinusParser.PER:
            case CodexLatinusParser.ACTIO:
            case CodexLatinusParser.VARIABILES:
            case CodexLatinusParser.MUNERA:
            case CodexLatinusParser.MAIOR:
            case CodexLatinusParser.RATIO:
            case CodexLatinusParser.REDDERE:
            case CodexLatinusParser.NEGACION:
            case CodexLatinusParser.BOOL:
            case CodexLatinusParser.PERGE:
            case CodexLatinusParser.INTERRUMPE:
                return true;

            default:
                return false;
        }
    }
}
