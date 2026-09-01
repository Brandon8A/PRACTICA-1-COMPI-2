grammar CodexLatinus;

//Gramatica
programa:   defVariable?
            defFuncion?
            defPrincipal
            FINIS_PRINCIPAL ';'
            ;

//***************************************************
//Apartado para definir variables, arreglos y estructuraas, este apartado puede estar o no
//***************************************************
defVariable:    VARIABILES MAYOR_QUE listaDeclaracion;

listaDeclaracion:   declaracionVariable*;//APARTADO QUE PUEDE CONTENER VARIAS DECLARACIONES DE VARIABLES POR ESO SE COLOCA '*' INDICA 0 O MUCHAS VECES

declaracionVariable:    declaracionDatoPrimitivo    # declaracionPrimitiva
                    |   declaracionArreglo          # declaracionParaArreglo
                    |   declaracionStructura        # declaracionEstructura
                    |   creacionStructura           # creacionEstructura
                    |   asignacion                  # asignacionVariable
                    ;

declaracionDatoPrimitivo:   ESTO ID ':' tipoDato (expresion)? ';';

declaracionArreglo:     SERIES ID '[' expresion ']' ':' tipoArreglo inicializacionArreglo? ';';

asignacion:     ID ASIGNACION expresion ';'
          |     accesoArreglo ASIGNACION expresion ';'
          |     asignacionStructura
          ;

declaracionStructura:   STRUCTURA ID '{' variable ';' (variable ';')* '}' FINIS ';';

expresion:      exprLogica;

exprLogica:     exprLogica OR exprLogica
          |     exprLogica AND exprLogica
          |     exprRelacional
          ;

exprRelacional:     exprRelacional IGUALDAD exprAritmetica
              |     exprRelacional DESIGUALDAD exprAritmetica
              |     exprRelacional MAYOR_QUE exprAritmetica
              |     exprRelacional MENOR_QUE exprAritmetica
              |     exprRelacional MAYOR_IGUAL_QUE exprAritmetica
              |     exprRelacional MENOR_IGUAL_QUE exprAritmetica
              |     exprAritmetica
              ;

exprAritmetica:     exprAritmetica (SUMA | RESTA) termino
              |     termino
              ;

termino:     termino (MULTIPLICACION | DIVISION) factor
       |     factor
       ;

factor:     NEGACION factor         # factorNegacion
      |     RESTA factor            # factorNegativo
      |     '(' expresion ')'       # factorParentesis
      |     valor                   # factorValor
      |     accesoArreglo           # factorArreglo
      |     llamarFuncion           # factorFuncion
      |     ID                      # factorVariable
      ;

tipoArreglo:    tipoDato
            |   ID
            ;

inicializacionArreglo:  '{' listaValores '}';

//AGREGAR ASIGNACION DE VALORES A LOS ARREGLOS
accesoArreglo:  ID '[' expresion ']';

listaValores:   expresion (',' expresion)*;

variable:      ESTO ID ':' tipoDato     # variablePrimitiva
        |      SERIES ID ':' ID         # variablePersonalizada
        |      ESTO ID ':' ID           # variableTipoObjeto
        ;

creacionStructura:      ESTO ID ':' ID '{' inicializacionStructura (',' inicializacionStructura)* '}' ;

inicializacionStructura:    ID ':' expresion;

asignacionStructura:    ID '.' ID ASIGNACION expresion ';'//Al ser una asignacion de una sola linea si le pondremos ';'
                   |    ID '.' ID '[' expresion ']' ASIGNACION '{' inicializacionStructura (',' inicializacionStructura)*'}';//Al no ser una asignacion de una sola linea no le pondremos ';'

accesoAtributoStructura:    ID ASIGNACION expresion
                       |    ID '[' expresion ']' ASIGNACION '{' inicializacionStructura (',' inicializacionStructura)* '}';

//TIPOS DE DATOS PRIMITIVO
tipoDato:   NUMERUS
        |   TEXTUM
        |   DECIMALIS
        |   LITTERA
        |   BOOL
        ;

valor:      ENTERO
        |   CADENA
        |   DECIMAL
        |   CARACTER
        |   VERUM
        |   FALSUS
        ;

//****************************************************************
//Apartado para definir funciones, puede estar o no en el archivo
//****************************************************************

defFuncion:     MUNERA MAYOR_QUE listaFuncion;

listaFuncion:   declaracionFuncion*;

declaracionFuncion:     funcionSinRetorno   # funcionActio
                  |     funcionConRetorno   # funcionRatio
                  |     llamarFuncion ';'   # llamadaFuncion
                  |     asignacion          # asignacionFuncion
                  ;


funcionSinRetorno:      ACTIO ID '(' parametros? ')' '{' sentenciaVariables? instrucciones '}' FINIS ';';

sentenciaVariables:     VARIABILES '[' listaDeclaracion ']';

instrucciones:      sentencia*;

sentencia:      sentenciaSi         # sentenciaCondicional
         |      ciclos              # sentenciaParaCiclo
         |      asignacion          # sentenciaAsignacion
         |      expresion  ';'      # sentenciaExpresion
         |      leerConsola         # sentenciaLeerConsola
         |      leerGuardar         # sentenciaLeerVariable
         |      imprimir            # sentenciaImprimir
         |      sentenciaPerge      # sentenciaParaContinuar
         |      sentenciaInterrumpe # sentenciaParaInterrumpir
         ;

instruccionesAliter:    sentencia
                   |    sentenciaPerge
                   |    sentenciaInterrumpe
                   |    REDDERE retorno ';'
                   ;

sentenciaSi:    SI '(' expresion ')' '{' instrucciones '}' (ALITER '(' expresion ')' '{' instruccionesAliter* '}')* (ALITER '{' instruccionesAliter* '}')? FINIS ';'
         /*
         |      sentenciaPerge
         |      sentenciaInterrumpe
         */
         ;

ciclos:     cicloDum        # cicloMientras
      |     cicloFacereDum  # cicloHacerMientras
      |     cicloPer        # cicloPara
      ;

cicloDum:   DUM '(' expresion ')' '{' instruccionesCiclo '}' FINIS ';';

instruccionesCiclo:     sentenciaCiclo*;

sentenciaCiclo:     sentenciaSi             # cicloSentenciaSi
              |     cicloDum                # sentenciaCicloMientras
              |     cicloFacereDum          # sentenciaCicloHacerMientras
              |     cicloPer                # sentenciaCicloPara
              |     sentenciaPerge          # instruccionContinuar
              |     sentenciaInterrumpe     # instruccionRomper
              |     asignacion              # cicloAsignacion
              |     expresion';'            # cicloExpresion
              |     REDDERE retorno ';'     # retornoEnCiclo
              |     imprimir                # cicloImpresion
              ;

cicloFacereDum:   FACERE '{' instruccionesCiclo '}' DUM '(' expresion ')' ';';

cicloPer:   PER '('ESTO ID ':' NUMERUS expresion ';' expresion ';' incremento ')' '{' instruccionesCiclo '}';

incremento:     ID SUMA_ABREVIADA
          |     ID RESTA_ABREVIADA
          ;

sentenciaPerge:     PERGE ';';

sentenciaInterrumpe:    INTERRUMPE ';';

funcionConRetorno:  RATIO tipoDato ID '(' parametros? ')' '{' sentenciaVariables? instrucciones REDDERE retorno ';' '}' FINIS ';' ;

parametros:     variable (',' variable)*;

retorno:    expresion
       |    llamarFuncion
       ;

llamarFuncion:      ID '(' argumentos? ')';

argumentos:     expresion (',' expresion)*;


//************************************************
//Funcion principal y obligatoria
//************************************************
defPrincipal:   MAIOR MAYOR_QUE listaInstrucciones;

listaInstrucciones:     instrucciones;

leerConsola:    LEER_TEXTO;

leerGuardar:    ID LEER_TEXTO;

imprimir:       IMPRIMIR_TEXTO valorImprimir (IMPRIMIR_TEXTO valorImprimir)* ';';

valorImprimir:  retorno;



//Lexer
//Palabras reservadas
FINIS_PRINCIPAL:    'FINIS';
NUMERUS:            'numerus';
TEXTUM:             'textum';
DECIMALIS:          'decimalis';
LITTERA:            'littera';
ESTO:               'esto';
SERIES:             'series';
VERUM:              'verum';
FALSUS:             'falsus';
STRUCTURA:          'structura';
SI:                 'si';
FINIS:              'finis';
ALITER:             'aliter';
DUM:                'dum';
FACERE:             'facere';
PER:                'per';
ACTIO:              'actio';
VARIABILES:         'VARIABILES';
MUNERA:             'MUNERA';
MAIOR:              'MAIOR';
RATIO:              'ratio';
REDDERE:            'reddere';
NEGACION:           'non';
BOOL:               'bool';
PERGE:              'perge';
INTERRUMPE:         'interrumpe';


//OPERACIONES
//ARITMETICOS
SUMA:               '+';
RESTA:              '-';
MULTIPLICACION:     '*';
DIVISION:           '/';

//TEXTO EN CONSOLA
LEER_TEXTO:         '<<';
IMPRIMIR_TEXTO:     '>>';

//RELACIONALES
IGUALDAD:           '==';
DESIGUALDAD:        '!=';
MENOR_QUE:          '<';
MAYOR_QUE:          '>';
MAYOR_IGUAL_QUE:    '>=';
MENOR_IGUAL_QUE:    '<=';
ASIGNACION:         '=';

//LOGICOS
AND:                '&&';
OR:                 '||';

//ABREVIADAS
SUMA_ABREVIADA:     '++';
RESTA_ABREVIADA:    '--';

//IDENTIFICADORES
ID:                 [a-zA-Z_] [a-zA-Z_0-9]*;

//NUMEROS
DECIMAL:            [0-9]+ '.' [0-9]+;
ENTERO:             [0-9]+;

//TEXTO
CARACTER:           '\'' . '\'';
CADENA:             '"' (~["\\] | '\\' .)* '"';

//ESPACIOS
ESPACIO:            [ \t\r\n]+ -> skip;
COMENTARIO_LINEA:   '//' ~[\r\n]* -> skip;

COMENTARIO_MULTILINEA: '##' .*? '##' -> skip;
