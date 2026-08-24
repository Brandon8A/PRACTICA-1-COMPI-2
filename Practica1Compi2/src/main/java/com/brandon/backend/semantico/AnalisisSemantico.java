/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.semantico;

import com.brandon.CodexLatinusBaseVisitor;
import com.brandon.CodexLatinusParser;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.antlr.v4.runtime.ParserRuleContext;

/**
 *
 * @author brandon
 */
public class AnalisisSemantico extends CodexLatinusBaseVisitor<TipoDato> {

    private final Deque<Map<String, Simbolo>> scopes = new ArrayDeque<>();
    private final Map<String, Funcion> funciones = new HashMap<>(); // Funciones globales
    private final Map<String, Estructura> estructuras = new HashMap<>();// Estructuras globales
    private final List<ErrorSemantico> errores = new ArrayList<>();// Errores encontrados
    private Funcion funcionActual = null;// Función actualmente analizada
    private int profundidadCiclo = 0;// Para controlar ciclos

    public AnalisisSemantico() {
        abrirScope();
    }

    public List<ErrorSemantico> getErrores() {
        return errores;
    }

    public boolean tieneErrores() {
        return !errores.isEmpty();
    }

    public Map<String, Funcion> getFunciones() {
        return funciones;
    }

    public Map<String, Estructura> getEstructuras() {
        return estructuras;
    }

    // SCOPES
    private void abrirScope() {
        scopes.push(new HashMap<>());
    }

    private void cerrarScope() {
        if (!scopes.isEmpty()) {
            scopes.pop();
        }
    }

    private boolean declararSimbolo(Simbolo simbolo) {
        Map<String, Simbolo> actual = scopes.peek();

        if (actual == null) {
            return false;
        }

        if (actual.containsKey(simbolo.nombre)) {
            return false;
        }
        actual.put(simbolo.nombre, simbolo);
        return true;
    }

    private Simbolo buscarSimbolo(String nombre) {
        for (Map<String, Simbolo> scope : scopes) {
            Simbolo simbolo = scope.get(nombre);

            if (simbolo != null) {
                return simbolo;
            }
        }
        return null;
    }

    // ERRORES
    private void error(ParserRuleContext ctx, String mensaje) {
        int linea = ctx != null && ctx.getStart() != null ? ctx.getStart().getLine() : -1;

        int columna = ctx != null && ctx.getStart() != null ? ctx.getStart().getCharPositionInLine() : -1;

        errores.add(new ErrorSemantico(linea, columna, mensaje));
    }

    // PROGRAMA
    @Override
    public TipoDato visitPrograma(CodexLatinusParser.ProgramaContext ctx) {
        return visitChildren(ctx);
    }

    // TIPOS
    private TipoDato obtenerTipo(CodexLatinusParser.TipoDatoContext ctx) {
        if (ctx == null) {
            return TipoDato.ERROR;
        }

        if (ctx.NUMERUS() != null) {
            return TipoDato.NUMERUS;
        }

        if (ctx.DECIMALIS() != null) {
            return TipoDato.DECIMALIS;
        }

        if (ctx.TEXTUM() != null) {
            return TipoDato.TEXTUM;
        }

        if (ctx.LITTERA() != null) {
            return TipoDato.LITTERA;
        }

        if (ctx.BOOL() != null) {
            return TipoDato.BOOL;
        }
        return TipoDato.ERROR;
    }

    private TipoDato obtenerTipo(CodexLatinusParser.TipoArregloContext ctx) {
        if (ctx == null) {
            return TipoDato.ERROR;
        }

        if (ctx.tipoDato() != null) {
            return obtenerTipo(ctx.tipoDato());
        }
        return TipoDato.ERROR;
    }

    // VALORES LITERALES
    @Override
    public TipoDato visitFactorValor(CodexLatinusParser.FactorValorContext ctx) {
        return visit(ctx.valor());
    }

    @Override
    public TipoDato visitValor(CodexLatinusParser.ValorContext ctx) {

        if (ctx.ENTERO() != null) {
            return TipoDato.NUMERUS;
        }

        if (ctx.DECIMAL() != null) {
            return TipoDato.DECIMALIS;
        }

        if (ctx.CADENA() != null) {
            return TipoDato.TEXTUM;
        }

        if (ctx.CARACTER() != null) {
            return TipoDato.LITTERA;
        }

        if (ctx.VERUM() != null || ctx.FALSUS() != null) {
            return TipoDato.BOOL;
        }
        return TipoDato.ERROR;
    }

    // FACTOR VARIABLE
    @Override
    public TipoDato visitFactorVariable(CodexLatinusParser.FactorVariableContext ctx) {
        String nombre = ctx.ID().getText();

        Simbolo simbolo = buscarSimbolo(nombre);

        if (simbolo == null) {
            error(ctx, "La variable '" + nombre + "' no ha sido declarada.");
            return TipoDato.ERROR;
        }
        return simbolo.tipo;
    }

    // FACTOR PARÉNTESIS
    @Override
    public TipoDato visitFactorParentesis(CodexLatinusParser.FactorParentesisContext ctx) {
        return visit(ctx.expresion());
    }

    // NEGACIÓN LÓGICA
    @Override
    public TipoDato visitFactorNegacion(CodexLatinusParser.FactorNegacionContext ctx) {
        TipoDato tipo = visit(ctx.factor());
        if (tipo == TipoDato.ERROR) {
            return TipoDato.ERROR;
        }
        if (tipo != TipoDato.BOOL) {
            error(ctx, "El operador 'non' requiere un valor de tipo bool. Se recibió: " + tipo);
            return TipoDato.ERROR;
        }

        return TipoDato.BOOL;
    }

    // NEGACIÓN NUMÉRICA
    @Override
    public TipoDato visitFactorNegativo(CodexLatinusParser.FactorNegativoContext ctx) {
        TipoDato tipo = visit(ctx.factor());

        if (tipo == TipoDato.ERROR) {
            return TipoDato.ERROR;
        }

        if (tipo == TipoDato.NUMERUS || tipo == TipoDato.DECIMALIS) {
            return tipo;
        }

        error(ctx, "El operador '-' unario solamente acepta numerus o decimalis. Se recibió: " + tipo);

        return TipoDato.ERROR;
    }

    // EXPRESIONES ARITMÉTICAS
    @Override
    public TipoDato visitExprAritmetica(CodexLatinusParser.ExprAritmeticaContext ctx) {

        if (ctx.exprAritmetica() == null) {
            return visit(ctx.termino());
        }

        // exprAritmetica:
        //      exprAritmetica (SUMA | RESTA) termino
        TipoDato izquierda = visit(ctx.exprAritmetica());

        TipoDato derecha = visit(ctx.termino());

        if (izquierda == TipoDato.ERROR || derecha == TipoDato.ERROR) {
            return TipoDato.ERROR;
        }
        if (ctx.SUMA() != null) {

            return resolverSuma(izquierda, derecha, ctx);
        }

        if (ctx.RESTA() != null) {
            return resolverOperacionNumerica(izquierda, derecha, "-", ctx);
        }
        return TipoDato.ERROR;
    }

    // SUMA / CONCATENACIÓN
    private TipoDato resolverSuma(TipoDato izquierda, TipoDato derecha, ParserRuleContext ctx) {

        if (izquierda == TipoDato.TEXTUM || derecha == TipoDato.TEXTUM) {
            return TipoDato.TEXTUM;
        }

        if (izquierda == TipoDato.BOOL || derecha == TipoDato.BOOL) {
            error(ctx, "No se puede utilizar '+' entre " + izquierda + " y " + derecha);
            return TipoDato.ERROR;
        }
        //Obtener tipo de dato con mayor jerarquia
        return TipoDato.mayor(izquierda, derecha);
    }

    // TERMINO
    @Override
    public TipoDato visitTermino(CodexLatinusParser.TerminoContext ctx) {
        if (ctx.termino() == null) {
            return visit(ctx.factor());
        }
        TipoDato izquierda = visit(ctx.termino());
        TipoDato derecha = visit(ctx.factor());
        if (izquierda == TipoDato.ERROR || derecha == TipoDato.ERROR) {
            return TipoDato.ERROR;
        }

        if (ctx.MULTIPLICACION() != null) {
            return resolverOperacionNumerica(izquierda, derecha, "*", ctx);
        }

        if (ctx.DIVISION() != null) {
            return resolverOperacionNumerica(izquierda, derecha, "/", ctx);
        }
        return TipoDato.ERROR;
    }

    // OPERACIONES NUMÉRICAS
    private TipoDato resolverOperacionNumerica(TipoDato izquierda, TipoDato derecha, String operador, ParserRuleContext ctx) {

        if (izquierda == TipoDato.TEXTUM || derecha == TipoDato.TEXTUM) {
            error(ctx, "El operador '" + operador + "' no puede utilizarse con textum.");
            return TipoDato.ERROR;
        }

        if (izquierda == TipoDato.BOOL || derecha == TipoDato.BOOL) {

            error(ctx, "El operador '" + operador + "' no puede utilizarse con bool.");
            return TipoDato.ERROR;
        }

        if (!izquierda.esNumerico() || !derecha.esNumerico()) {
            error(ctx, "El operador '" + operador + "' requiere operandos numéricos.");
            return TipoDato.ERROR;
        }
        return TipoDato.mayor(izquierda, derecha);
    }

    // EXPRESIONES RELACIONALES
    @Override
    public TipoDato visitExprRelacional(CodexLatinusParser.ExprRelacionalContext ctx) {

        if (ctx.exprRelacional() == null) {
            return visit(ctx.exprAritmetica());
        }

        TipoDato izquierda = visit(ctx.exprRelacional());

        TipoDato derecha = visit(ctx.exprAritmetica());

        if (izquierda == TipoDato.ERROR || derecha == TipoDato.ERROR) {
            return TipoDato.ERROR;
        }

        if (ctx.IGUALDAD() != null || ctx.DESIGUALDAD() != null) {

            if (!tiposComparables(izquierda, derecha)) {
                error(ctx, "No se pueden comparar los tipos " + izquierda + " y " + derecha);
                return TipoDato.ERROR;
            }
            return TipoDato.BOOL;
        }

        if (!izquierda.esNumerico() || !derecha.esNumerico()) {
            error(ctx, "Los operadores relacionales requieren operandos numéricos.");
            return TipoDato.ERROR;
        }
        return TipoDato.BOOL;
    }

    // COMPARACIÓN DE TIPOS
    private boolean tiposComparables(TipoDato a, TipoDato b) {

        if (a == TipoDato.ERROR || b == TipoDato.ERROR) {
            return false;
        }

        if (a == b) {
            return true;
        }

        if (a == TipoDato.TEXTUM || b == TipoDato.TEXTUM) {

            return false;
        }

        if (a == TipoDato.BOOL || b == TipoDato.BOOL) {
            return false;
        }
        return a.esNumerico() && b.esNumerico();
    }

    // EXPRESIONES LÓGICAS
    @Override
    public TipoDato visitExprLogica(CodexLatinusParser.ExprLogicaContext ctx) {

        if (ctx.exprRelacional() != null) {
            return visit(ctx.exprRelacional());
        }

        TipoDato izquierda = visit(ctx.exprLogica(0));

        TipoDato derecha = visit(ctx.exprLogica(1));

        if (izquierda == TipoDato.ERROR || derecha == TipoDato.ERROR) {
            return TipoDato.ERROR;
        }

        if (izquierda != TipoDato.BOOL || derecha != TipoDato.BOOL) {
            error(ctx, "Los operadores lógicos requieren operandos de tipo bool. Se recibieron " + izquierda + " y " + derecha);
            return TipoDato.ERROR;
        }
        return TipoDato.BOOL;
    }

    // DECLARACIÓN DE VARIABLES PRIMITIVAS
    @Override
    public TipoDato visitDeclaracionPrimitiva(CodexLatinusParser.DeclaracionPrimitivaContext ctx) {

        CodexLatinusParser.DeclaracionDatoPrimitivoContext declaracion = ctx.declaracionDatoPrimitivo();

        String nombre = declaracion.ID().getText();

        TipoDato tipo = obtenerTipo(declaracion.tipoDato());

        if (buscarEnScopeActual(nombre) != null) {
            error(ctx, "La variable '" + nombre + "' ya fue declarada en este ámbito.");
            return TipoDato.ERROR;
        }
        Simbolo simbolo = new Simbolo(nombre, tipo, Simbolo.Categoria.VARIABLE);
        declararSimbolo(simbolo);

        if (declaracion.expresion() != null) {
            TipoDato tipoExpresion = visit(declaracion.expresion());
            if (!esAsignable(tipo, tipoExpresion)) {
                error(ctx, "No se puede asignar " + tipoExpresion + " a '" + nombre + "' porque su tipo es " + tipo);
            }
        }
        return tipo;
    }

    // ASIGNACIONES
    @Override
    public TipoDato visitAsignacionVariable(CodexLatinusParser.AsignacionVariableContext ctx) {
        return visit(ctx.asignacion());
    }

    @Override
    public TipoDato visitAsignacion(CodexLatinusParser.AsignacionContext ctx) {
        //ID = expresion;
        if (ctx.ID() != null && ctx.accesoArreglo() == null && ctx.asignacionStructura() == null) {

            String nombre = ctx.ID().getText();

            Simbolo simbolo = buscarSimbolo(nombre);

            if (simbolo == null) {
                error(ctx, "La variable '" + nombre + "' no ha sido declarada.");
                return TipoDato.ERROR;
            }

            TipoDato tipoExpresion = visit(ctx.expresion());
            if (!esAsignable(simbolo.tipo, tipoExpresion)) {
                error(ctx, "No se puede asignar " + tipoExpresion + " a la variable '" + nombre + "' de tipo " + simbolo.tipo);
                return TipoDato.ERROR;
            }
            return simbolo.tipo;
        }

        if (ctx.accesoArreglo() != null) {
            TipoDato tipoArreglo = visit(ctx.accesoArreglo());

            TipoDato tipoExpresion = visit(ctx.expresion());

            if (!esAsignable(tipoArreglo, tipoExpresion)) {
                error(ctx, "Tipos incompatibles en asignación de arreglo: " + tipoArreglo + " = " + tipoExpresion);
                return TipoDato.ERROR;
            }
            return tipoArreglo;
        }

        //Asignacion estructura
        if (ctx.asignacionStructura() != null) {
            return visit(ctx.asignacionStructura());
        }
        return TipoDato.ERROR;
    }

    // COMPATIBILIDAD DE ASIGNACIONES
    private boolean esAsignable(TipoDato esperado, TipoDato obtenido) {

        if (esperado == TipoDato.ERROR || obtenido == TipoDato.ERROR) {
            return false;
        }

        //Mismo tipo
        if (esperado == obtenido) {
            return true;
        }

        //TEXTUM no participa en conversiones implicitas de asignacion
        if (esperado == TipoDato.TEXTUM || obtenido == TipoDato.TEXTUM) {
            return false;
        }

        //BOoleano no se mezcla con tipos numericos
        if (esperado == TipoDato.BOOL
                || obtenido == TipoDato.BOOL) {

            return false;
        }

        if (esperado.esNumerico() && obtenido.esNumerico()) {
            return obtenido.getJerarquia() <= esperado.getJerarquia();
        }
        return false;
    }

    private Simbolo buscarEnScopeActual(String nombre) {
        Map<String, Simbolo> actual = scopes.peek();
        if (actual == null) {
            return null;
        }
        return actual.get(nombre);
    }

    // ARREGLOS
    @Override
    public TipoDato visitDeclaracionParaArreglo(CodexLatinusParser.DeclaracionParaArregloContext ctx) {
        CodexLatinusParser.DeclaracionArregloContext declaracion = ctx.declaracionArreglo();

        String nombre = declaracion.ID().getText();

        if (buscarEnScopeActual(nombre) != null) {
            error(ctx, "El arreglo '" + nombre + "' ya fue declarado.");
            return TipoDato.ERROR;
        }
        TipoDato tipoElemento = obtenerTipo(declaracion.tipoArreglo());
        TipoDato tipoTamano = visit(declaracion.expresion());
        if (tipoTamano != TipoDato.NUMERUS) {
            error(ctx, "El tamaño de un arreglo debe ser de tipo numerus.");
        }

        Simbolo simbolo = new Simbolo(nombre, tipoElemento, Simbolo.Categoria.ARREGLO);
        simbolo.esArreglo = true;
        declararSimbolo(simbolo);

        if (declaracion.inicializacionArreglo() != null) {
            CodexLatinusParser.ListaValoresContext lista = declaracion.inicializacionArreglo().listaValores();
            for (CodexLatinusParser.ExpresionContext expresion : lista.expresion()) {
                TipoDato tipoValor = visit(expresion);
                if (!esAsignable(tipoElemento, tipoValor)) {
                    error(ctx, "El valor de inicialización " + tipoValor + " no es compatible con " + tipoElemento);
                }
            }
        }
        return tipoElemento;
    }

    @Override
    public TipoDato visitFactorArreglo(CodexLatinusParser.FactorArregloContext ctx) {
        return visit(ctx.accesoArreglo());
    }

    @Override
    public TipoDato visitAccesoArreglo(CodexLatinusParser.AccesoArregloContext ctx) {
        String nombre = ctx.ID().getText();
        Simbolo simbolo = buscarSimbolo(nombre);

        if (simbolo == null) {
            error(ctx, "El arreglo '" + nombre + "' no ha sido declarado.");
            return TipoDato.ERROR;
        }
        if (!simbolo.esArreglo) {
            error(ctx, "'" + nombre + "' no es un arreglo.");
            return TipoDato.ERROR;
        }

        TipoDato indice = visit(ctx.expresion());
        if (indice != TipoDato.NUMERUS) {
            error(ctx, "El índice de un arreglo debe ser de tipo numerus.");
            return TipoDato.ERROR;
        }
        return simbolo.tipo;
    }

    // ESTRUCTURAS
    @Override
    public TipoDato visitDeclaracionEstructura(CodexLatinusParser.DeclaracionEstructuraContext ctx) {

        CodexLatinusParser.DeclaracionStructuraContext estructuraCtx = ctx.declaracionStructura();

        String nombre = estructuraCtx.ID().getText();

        // Verificar estructura duplicada
        if (estructuras.containsKey(nombre)) {

            error(ctx, "La estructura '" + nombre + "' ya fue declarada.");
            return TipoDato.ERROR;
        }

        Estructura estructura = new Estructura(nombre);

        // Analizar cada atributo
        for (CodexLatinusParser.VariableContext variable : estructuraCtx.variable()) {
            visitarVariableEstructura(variable, estructura);
        }
        estructuras.put(nombre, estructura);
        return TipoDato.VOID;
    }

    //Metodo auxiliar
    private void visitarVariableEstructura(CodexLatinusParser.VariableContext variable, Estructura estructura) {
        if (variable instanceof CodexLatinusParser.VariablePrimitivaContext) {
            CodexLatinusParser.VariablePrimitivaContext ctx = (CodexLatinusParser.VariablePrimitivaContext) variable;
            String nombreVariable = ctx.ID().getText();

            TipoDato tipo = obtenerTipo(ctx.tipoDato());

            if (estructura.atributos.containsKey(nombreVariable)) {
                error(ctx, "El atributo '" + nombreVariable + "' ya fue declarado en la estructura '" + estructura.nombre + "'.");
                return;
            }

            estructura.atributos.put(nombreVariable, tipo);

        } else if (variable instanceof CodexLatinusParser.VariablePersonalizadaContext) {

            CodexLatinusParser.VariablePersonalizadaContext ctx = (CodexLatinusParser.VariablePersonalizadaContext) variable;

            String nombreVariable = ctx.ID(0).getText();

            String nombreTipo = ctx.ID(1).getText();

            if (estructura.atributos.containsKey(nombreVariable)) {
                error(ctx, "El atributo '" + nombreVariable + "' ya fue declarado en la estructura '" + estructura.nombre + "'.");
                return;
            }

            // Verificar que la estructura utilizada exista
            if (!estructuras.containsKey(nombreTipo)) {
                error(ctx, "El tipo de estructura '" + nombreTipo + "' no ha sido declarado.");
                return;
            }
            estructura.atributos.put(nombreVariable, TipoDato.VOID);
        }
    }

    // CREACIÓN DE ESTRUCTURA
    @Override
    public TipoDato visitCreacionEstructura(CodexLatinusParser.CreacionEstructuraContext ctx) {

        CodexLatinusParser.CreacionStructuraContext creacion = ctx.creacionStructura();

        String nombreVariable = creacion.ID(0).getText();

        String nombreEstructura = creacion.ID(1).getText();

        if (buscarEnScopeActual(nombreVariable) != null) {
            error(ctx, "La variable '" + nombreVariable + "' ya fue declarada.");
            return TipoDato.ERROR;
        }
        Estructura estructura = estructuras.get(nombreEstructura);
        if (estructura == null) {
            error(ctx, "La estructura '" + nombreEstructura + "' no ha sido declarada.");
            return TipoDato.ERROR;
        }

        for (CodexLatinusParser.InicializacionStructuraContext inicializacion : creacion.inicializacionStructura()) {
            String atributo = inicializacion.ID().getText();
            TipoDato tipoAtributo = estructura.atributos.get(atributo);
            if (tipoAtributo == null) {
                error(inicializacion, "La estructura '" + nombreEstructura + "' no posee el atributo '" + atributo + "'.");
                continue;
            }

            TipoDato tipoValor = visit(inicializacion.expresion());
            if (!esAsignable(tipoAtributo, tipoValor)) {
                error(inicializacion, "El atributo '" + atributo + "' requiere " + tipoAtributo + " pero recibió " + tipoValor);
            }
        }

        Simbolo simbolo = new Simbolo(nombreVariable, TipoDato.VOID, Simbolo.Categoria.ESTRUCTURA);

        simbolo.nombreTipoEstructura = nombreEstructura;

        declararSimbolo(simbolo);

        return TipoDato.VOID;
    }

    // ASIGNACIÓN A ESTRUCTURA
    @Override
    public TipoDato visitAsignacionStructura(CodexLatinusParser.AsignacionStructuraContext ctx) {

        String nombreVariable = ctx.ID(0).getText();

        String atributo = ctx.ID(1).getText();

        Simbolo simbolo = buscarSimbolo(nombreVariable);

        if (simbolo == null) {
            error(ctx, "La estructura '" + nombreVariable + "' no ha sido declarada.");
            return TipoDato.ERROR;
        }

        if (simbolo.categoria != Simbolo.Categoria.ESTRUCTURA) {
            error(ctx, "'" + nombreVariable + "' no es una estructura.");
            return TipoDato.ERROR;
        }
        Estructura estructura = estructuras.get(simbolo.nombreTipoEstructura);

        if (estructura == null) {
            error(ctx, "No se encontró la definición de la estructura.");
            return TipoDato.ERROR;
        }

        TipoDato tipoAtributo = estructura.atributos.get(atributo);

        if (tipoAtributo == null) {
            error(ctx, "El atributo '" + atributo + "' no existe en la estructura.");
            return TipoDato.ERROR;
        }

        if (ctx.expresion() != null) {
            TipoDato tipoValor = visit(ctx.expresion());
            if (!esAsignable(tipoAtributo, tipoValor)) {
                error(ctx, "El atributo '" + atributo + "' es de tipo " + tipoAtributo + " y se intentó asignar " + tipoValor);
                return TipoDato.ERROR;
            }
            return tipoAtributo;
        }

        if (ctx.inicializacionStructura() != null) {

            for (CodexLatinusParser.InicializacionStructuraContext inicializacion : ctx.inicializacionStructura()) {
                visit(inicializacion);
            }
            return tipoAtributo;
        }
        return TipoDato.ERROR;
    }

    // FUNCIONES - ACTIO
    @Override
    public TipoDato visitFuncionActio(CodexLatinusParser.FuncionActioContext ctx) {
        CodexLatinusParser.FuncionSinRetornoContext funcionCtx = ctx.funcionSinRetorno();

        String nombre = funcionCtx.ID().getText();

        if (funciones.containsKey(nombre)) {
            error(ctx, "La función '" + nombre + "' ya fue declarada.");
            return TipoDato.ERROR;
        }

        Funcion funcion = new Funcion(nombre, TipoDato.VOID);

        funciones.put(nombre, funcion);

        Funcion anterior = funcionActual;

        funcionActual = funcion;

        abrirScope();
        //Parametros
        if (funcionCtx.parametros() != null) {
            registrarParametros(funcionCtx.parametros(), funcion);
        }

        //Variables locales e instrucciones
        if (funcionCtx.sentenciaVariables() != null) {
            visit(funcionCtx.sentenciaVariables());
        }

        visit(funcionCtx.instrucciones());

        cerrarScope();

        funcionActual = anterior;

        return TipoDato.VOID;
    }

    // FUNCIONES - RATIO
    @Override
    public TipoDato visitFuncionRatio(CodexLatinusParser.FuncionRatioContext ctx) {

        CodexLatinusParser.FuncionConRetornoContext funcionCtx = ctx.funcionConRetorno();

        String nombre = funcionCtx.ID().getText();

        TipoDato tipoRetorno = obtenerTipo(funcionCtx.tipoDato());

        if (funciones.containsKey(nombre)) {
            error(ctx, "La función '" + nombre + "' ya fue declarada.");
            return TipoDato.ERROR;
        }

        Funcion funcion = new Funcion(nombre, tipoRetorno);

        funciones.put(nombre, funcion);
        Funcion anterior = funcionActual;

        funcionActual = funcion;

        abrirScope();

        if (funcionCtx.parametros() != null) {
            registrarParametros(funcionCtx.parametros(), funcion);
        }

        if (funcionCtx.sentenciaVariables() != null) {
            visit(funcionCtx.sentenciaVariables());
        }

        visit(funcionCtx.instrucciones());

        //Validar reddere
        TipoDato tipoRetornoReal = visit(funcionCtx.retorno());

        if (!esAsignable(tipoRetorno, tipoRetornoReal)) {
            error(ctx, "La función '" + nombre + "' debe retornar " + tipoRetorno + " pero retorna " + tipoRetornoReal);
        }

        cerrarScope();
        funcionActual = anterior;
        return tipoRetorno;
    }

    // PARÁMETROS
    private void registrarParametros(CodexLatinusParser.ParametrosContext ctx, Funcion funcion) {
        for (CodexLatinusParser.VariableContext variable : ctx.variable()) {
            if (variable instanceof CodexLatinusParser.VariablePrimitivaContext) {
                CodexLatinusParser.VariablePrimitivaContext primitiva = (CodexLatinusParser.VariablePrimitivaContext) variable;
                String nombre = primitiva.ID().getText();
                TipoDato tipo = obtenerTipo(primitiva.tipoDato());

                // Verificar parámetro duplicado
                if (funcion.parametros.containsKey(nombre)) {
                    error(variable, "El parámetro '" + nombre + "' está duplicado.");
                    continue;
                }

                // Registrar parámetro en la función
                funcion.parametros.put(nombre, tipo);

                // Registrar parámetro en la tabla de símbolos
                declararSimbolo(new Simbolo(nombre, tipo, Simbolo.Categoria.PARAMETRO));
            } else if (variable instanceof CodexLatinusParser.VariablePersonalizadaContext) {
                CodexLatinusParser.VariablePersonalizadaContext personalizada = (CodexLatinusParser.VariablePersonalizadaContext) variable;

                String nombre = personalizada.ID(0).getText();

                String nombreTipo = personalizada.ID(1).getText();

                // Verificar parámetro duplicado
                if (funcion.parametros.containsKey(nombre)) {
                    error(variable, "El parámetro '" + nombre + "' está duplicado.");
                    continue;
                }

                //Verificar que exista
                if (!estructuras.containsKey(nombreTipo)) {
                    error(variable, "El tipo '" + nombreTipo + "' utilizado por el parámetro '"+ nombre+ "' no se declaro");
                    continue;
                }
                
                TipoDato tipo = TipoDato.VOID;

                // Registrar parámetro en la función
                funcion.parametros.put(nombre, tipo);

                // Registrar parámetro en la tabla de símbolos
                declararSimbolo(new Simbolo(nombre, tipo, Simbolo.Categoria.PARAMETRO));
            }
        }
    }

    // LLAMADA A FUNCIÓN
    @Override
    public TipoDato visitFactorFuncion(CodexLatinusParser.FactorFuncionContext ctx) {
        return visit(ctx.llamarFuncion());
    }

    @Override
    public TipoDato visitLlamarFuncion(CodexLatinusParser.LlamarFuncionContext ctx) {

        String nombre = ctx.ID().getText();

        Funcion funcion = funciones.get(nombre);

        if (funcion == null) {
            error(ctx, "La función '" + nombre + "' no ha sido declarada.");
            return TipoDato.ERROR;
        }
        List<TipoDato> argumentos = new ArrayList<>();

        if (ctx.argumentos() != null) {
            for (CodexLatinusParser.ExpresionContext expresion : ctx.argumentos().expresion()) {

                argumentos.add(visit(expresion));
            }
        }

        if (argumentos.size() != funcion.parametros.size()) {
            error(ctx, "La función '" + nombre + "' requiere " + funcion.parametros.size() + " argumentos, pero recibió " + argumentos.size());
            return funcion.tipoRetorno;
        }
        int i = 0;

        for (TipoDato tipoArgumento : argumentos) {
            TipoDato tipoParametro = new ArrayList<>(funcion.parametros.values()).get(i);
            if (!esAsignable(tipoParametro, tipoArgumento)) {
                error(ctx, "El argumento " + (i + 1) + " de '" + nombre + "' requiere " + tipoParametro + " pero recibió " + tipoArgumento);
            }
            i++;
        }
        return funcion.tipoRetorno;
    }

    // RETORNO
    @Override
    public TipoDato visitRetorno(CodexLatinusParser.RetornoContext ctx) {
        if (ctx.expresion() != null) {
            return visit(ctx.expresion());
        }
        if (ctx.llamarFuncion() != null) {
            return visit(ctx.llamarFuncion());
        }
        return TipoDato.ERROR;
    }

    // CONDICIONAL SI
    @Override
    public TipoDato visitSentenciaCondicional(CodexLatinusParser.SentenciaCondicionalContext ctx) {

        CodexLatinusParser.SentenciaSiContext sentencia = ctx.sentenciaSi();

        //Primera condicion
        TipoDato condicion = visit(sentencia.expresion(0));

        validarCondicion(condicion, sentencia);

        //ALITER (condición)
        for (int i = 1; i < sentencia.expresion().size(); i++) {

            TipoDato condicionAliter = visit(sentencia.expresion(i));

            validarCondicion(condicionAliter, sentencia);
        }

        return TipoDato.VOID;
    }

    private void validarCondicion(TipoDato tipo, ParserRuleContext ctx) {
        if (tipo != TipoDato.BOOL) {
            error(ctx, "La condición debe ser de tipo bool. Se recibió: " + tipo);
        }
    }

    // CICLOS
    @Override
    public TipoDato visitSentenciaParaCiclo(CodexLatinusParser.SentenciaParaCicloContext ctx) {
        return visit(ctx.ciclos());
    }

    @Override
    public TipoDato visitCicloMientras(CodexLatinusParser.CicloMientrasContext ctx) {

        CodexLatinusParser.CicloDumContext ciclo = ctx.cicloDum();

        TipoDato condicion = visit(ciclo.expresion());

        validarCondicion(condicion, ciclo);

        profundidadCiclo++;

        visit(ciclo.instruccionesCiclo());

        profundidadCiclo--;

        return TipoDato.VOID;
    }

    @Override
    public TipoDato visitCicloHacerMientras(CodexLatinusParser.CicloHacerMientrasContext ctx) {

        CodexLatinusParser.CicloFacereDumContext ciclo = ctx.cicloFacereDum();

        profundidadCiclo++;

        visit(ciclo.instruccionesCiclo());

        profundidadCiclo--;

        TipoDato condicion = visit(ciclo.expresion());

        validarCondicion(condicion, ciclo);

        return TipoDato.VOID;
    }

    // CICLO PER
    @Override
    public TipoDato visitCicloPara(CodexLatinusParser.CicloParaContext ctx) {

        CodexLatinusParser.CicloPerContext ciclo = ctx.cicloPer();

        abrirScope();

        String nombre = ciclo.ID().getText();

        if (buscarEnScopeActual(nombre) != null) {
            error(ctx, "La variable de control '" + nombre + "' ya existe.");
        } else {
            declararSimbolo(new Simbolo(nombre, TipoDato.NUMERUS, Simbolo.Categoria.VARIABLE));
        }

        //Inicializacion
        TipoDato inicializacion = visit(ciclo.expresion(0));

        if (!esAsignable(TipoDato.NUMERUS, inicializacion)) {
            error(ciclo, "La variable de control 'per' debe inicializarse con un tipo compatible con numerus.");
        }

        //Condicion
        TipoDato condicion = visit(ciclo.expresion(1));

        validarCondicion(condicion, ciclo);

        //Incremento
        validarIncremento(ciclo.incremento());

        profundidadCiclo++;

        visit(ciclo.instruccionesCiclo());

        profundidadCiclo--;

        cerrarScope();

        return TipoDato.VOID;
    }

    // INCREMENTO
    private void validarIncremento(CodexLatinusParser.IncrementoContext ctx) {
        String nombre = ctx.ID().getText();
        Simbolo simbolo = buscarSimbolo(nombre);

        if (simbolo == null) {
            error(ctx, "La variable '" + nombre + "' no ha sido declarada.");
            return;
        }

        if (simbolo.tipo != TipoDato.NUMERUS) {
            error(ctx, "Los operadores ++ y -- requieren una variable numerus.");
        }
    }

    // PERGE
    @Override
    public TipoDato visitInstruccionContinuar(CodexLatinusParser.InstruccionContinuarContext ctx) {
        if (profundidadCiclo <= 0) {
            error(ctx, "'perge' solamente puede utilizarse dentro de un ciclo.");
        }
        return TipoDato.VOID;
    }

    // INTERRUMPE
    @Override
    public TipoDato visitInstruccionRomper(CodexLatinusParser.InstruccionRomperContext ctx) {
        if (profundidadCiclo <= 0) {
            error(ctx, "'interrumpe' solamente puede utilizarse dentro de un ciclo.");
        }
        return TipoDato.VOID;
    }

    // LECTURA
    @Override
    public TipoDato visitSentenciaLeerVariable(CodexLatinusParser.SentenciaLeerVariableContext ctx) {

        String nombre = ctx.leerGuardar().ID().getText();

        Simbolo simbolo = buscarSimbolo(nombre);

        if (simbolo == null) {
            error(ctx, "La variable '" + nombre + "' no ha sido declarada.");
            return TipoDato.ERROR;
        }

        //LEER_TEXTO devuelve textum.
        if (!esAsignable(simbolo.tipo, TipoDato.TEXTUM)) {
            error(ctx, "La lectura desde consola produce textum y no puede asignarse a " + simbolo.tipo);
        }

        return simbolo.tipo;
    }

    // IMPRESIÓN
    @Override
    public TipoDato visitSentenciaImprimir(CodexLatinusParser.SentenciaImprimirContext ctx) {

        CodexLatinusParser.ImprimirContext imprimir
                = ctx.imprimir();

        for (CodexLatinusParser.ValorImprimirContext valor
                : imprimir.valorImprimir()) {

            TipoDato tipo
                    = visit(valor);

            if (tipo == TipoDato.ERROR) {

                error(
                        valor,
                        "No se puede imprimir "
                        + "una expresión con tipo inválido."
                );
            }
        }

        return TipoDato.VOID;
    }

    // UTILIDADES
    private static class Simbolo {

        enum Categoria {
            VARIABLE,
            PARAMETRO,
            ARREGLO,
            ESTRUCTURA
        }

        String nombre;
        TipoDato tipo;
        Categoria categoria;

        boolean esArreglo = false;

        String nombreTipoEstructura;

        Simbolo(
                String nombre,
                TipoDato tipo,
                Categoria categoria) {

            this.nombre = nombre;
            this.tipo = tipo;
            this.categoria = categoria;
        }
    }

    private static class Funcion {

        String nombre;
        TipoDato tipoRetorno;

        Map<String, TipoDato> parametros = new LinkedHashMap<>();//LinkedHasMap para que los alamacene en orden en que se fueron ingresando

        Funcion(
                String nombre,
                TipoDato tipoRetorno) {

            this.nombre = nombre;
            this.tipoRetorno = tipoRetorno;
        }
    }

    private static class Estructura {

        String nombre;
        Map<String, TipoDato> atributos = new HashMap<>();

        Estructura(String nombre) {
            this.nombre = nombre;
        }
    }

    // ERROR SEMÁNTICO
    public static class ErrorSemantico {

        private final int linea;
        private final int columna;
        private final String mensaje;

        public ErrorSemantico(int linea, int columna, String mensaje) {
            this.linea = linea;
            this.columna = columna;
            this.mensaje = mensaje;
        }

        public int getLinea() {
            return linea;
        }

        public int getColumna() {
            return columna;
        }

        public String getMensaje() {
            return mensaje;
        }

        @Override
        public String toString() {
            return "Error semántico [línea " + linea + ", columna " + columna + "]: " + mensaje;
        }
    }
}
