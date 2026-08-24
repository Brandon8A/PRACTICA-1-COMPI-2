/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.brandon.backend.AST;

/**
 *
 * @author brandon
 */
public enum TipoNodo {
    // Estructura general
    PROGRAMA,
    REGLA,

    // Declaraciones
    DECLARACION_VARIABLE,
    DECLARACION_ARREGLO,
    DECLARACION_ESTRUCTURA,
    CREACION_ESTRUCTURA,
    VARIABLE,
    PARAMETRO,

    // Operaciones
    ASIGNACION,
    ASIGNACION_ESTRUCTURA,

    // Estructuras de control
    CONDICION,
    CICLO,
    CICLO_MIENTRAS,
    CICLO_HACER_MIENTRAS,
    CICLO_PARA,
    INCREMENTO,
    CONTINUAR,
    ROMPER,

    // Funciones
    FUNCION,
    FUNCION_SIN_RETORNO,
    FUNCION_CON_RETORNO,
    LLAMADA_FUNCION,
    ARGUMENTOS,
    RETORNO,

    // Entrada / salida
    LECTURA,
    IMPRESION,

    // Expresiones
    EXPRESION,
    EXPRESION_LOGICA,
    EXPRESION_RELACIONAL,
    EXPRESION_ARITMETICA,
    TERMINO,
    FACTOR,

    OPERADOR_LOGICO,
    OPERADOR_RELACIONAL,
    OPERADOR_ARITMETICO,

    // Arreglos / estructuras
    ACCESO_ARREGLO,
    LISTA_VALORES,
    INICIALIZACION_ARREGLO,
    ACCESO_ATRIBUTO,
    INICIALIZACION_ESTRUCTURA,

    // Tipos y valores
    TIPO_DATO,
    TIPO_ARREGLO,
    VALOR,

    // Hojas
    IDENTIFICADOR,
    PALABRA_RESERVADA,
    LITERAL,
    SIMBOLO,

    // Seguridad / fallback
    DESCONOCIDO
}
