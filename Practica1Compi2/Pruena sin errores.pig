VARIABILES>
esto nombre : textum "Somos la resistencia";
esto gravedad : decimalis 9.81;
esto inicial : littera 'a';
esto resultado : numerus;
esto comandante : textum;
esto edad : numerus;
esto fuerza : numerus;
esto cifrado : bool;


esto mi_entero : numerus 10;
mi_entero = 23;

esto mi_booleano : bool falsus;
mi_booleano = verum || 1==1 ;

esto mi_cadena : textum "Texto";
mi_cadena = "Otro texto " + 10 + " mas texto";

esto mi_float : decimalis 12.4;
mi_float = 17/2;

structura Persona {
    esto nombre: textum,
    esto edad: numerus
} finis;

esto mi_personaje : Persona {
    nombre: "Brandon",
    edad: 25
}

structura Animal {
    esto nombre: textum,
    esto apodo: textum
} finis;

structura Selva {
    esto especie : textum,
    series animales : Animal
} finis;

MUNERA>

actio atacarCerdos(esto fuerza : numerus, esto precision : decimalis)
{
    VARIABILES[
        // solo al principio de la funcion se pueden definir variables
        // la seccion es opcional
    ]
    // Cuerpo de la función
    // ... lógica aquí
    si(5 < 4){

    }finis;

    dum(5){
    }finis;

    facere{

    }dum (x<10);

    per(esto i : numerus 0; i < 10; i++){

    }
} finis;

// Llamada a la función
atacarCerdos(10, 0.5);

// Definición de funcion con retorno
ratio numerus calcularPoder(
    esto fuerza : numerus, esto precision : decimalis
) {
    VARIABILES[
       esto total : numerus fuerza * 2;
    ]
    reddere total; // Retorno de valor
} finis;

// Llamada con asignación
resultado =  calcularPoder(10, 0.5);

MAIOR>
    >> "Hola comandante!" ;
    >> "Ingresa tu nombre por favor" ;
    comandante <<
    >> "Bienvenido" >> comandante ;
    >> "Ingresa tu edad" ;

    si (edad >= 18) {
        cifrado = verum;
        fuerza = 12;
    } finis ;

    >> "Tu poder es: ">>  calcularPoder(fuerza, 10.7);
    >> "La puerta esta cifrada?" >> cifrado ;

FINIS;

