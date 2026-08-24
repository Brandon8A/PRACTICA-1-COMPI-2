/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.brandon.backend.configuracion;

import com.brandon.CodexLatinusLexer;
import java.awt.Color;
import javax.swing.JTextPane;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;

/**
 *
 * @author brandon
 */
public class ColoreadorCodigo {
    // Definición de colores para la gramática CodexLatinus
    private static final SimpleAttributeSet ATTR_PALABRA_CLAVE = crearEstilo(new Color(147, 112, 219), true); // Morado 
    private static final SimpleAttributeSet ATTR_TIPO_DATO = crearEstilo(new Color(65, 105, 225), true);     // Azul 
    private static final SimpleAttributeSet ATTR_CADENA = crearEstilo(new Color(34, 139, 34), false);        // Verde
    private static final SimpleAttributeSet ATTR_NUMERO = crearEstilo(new Color(255, 140, 0), false);        // Naranja
    private static final SimpleAttributeSet ATTR_COMENTARIO = crearEstilo(new Color(128, 128, 128), false);   // Gris
    private static final SimpleAttributeSet ATTR_DEFECTO = crearEstilo(Color.BLACK, false);

    private static SimpleAttributeSet crearEstilo(Color c, boolean negrita) {
        SimpleAttributeSet set = new SimpleAttributeSet();
        StyleConstants.setForeground(set, c);
        StyleConstants.setBold(set, negrita);
        return set;
    }

    public static void colorear(JTextPane editor) {
        String texto = editor.getText();
        StyledDocument doc = editor.getStyledDocument();

        // Resetea formato base
        doc.setCharacterAttributes(0, texto.length(), ATTR_DEFECTO, true);

        if (texto.trim().isEmpty()) return;

        CodexLatinusLexer lexer = new CodexLatinusLexer(CharStreams.fromString(texto));
        Token token;

        while ((token = lexer.nextToken()).getType() != Token.EOF) {
            int inicio = token.getStartIndex();
            int longitud = token.getStopIndex() - inicio + 1;

            switch (token.getType()) {
                // Reservadas
                case CodexLatinusLexer.ESTO:
                case CodexLatinusLexer.SERIES:
                case CodexLatinusLexer.STRUCTURA:
                case CodexLatinusLexer.SI:
                case CodexLatinusLexer.ALITER:
                case CodexLatinusLexer.DUM:
                case CodexLatinusLexer.FACERE:
                case CodexLatinusLexer.PER:
                case CodexLatinusLexer.ACTIO:
                case CodexLatinusLexer.RATIO:
                case CodexLatinusLexer.FINIS:
                case CodexLatinusLexer.FINIS_PRINCIPAL:
                case CodexLatinusLexer.VARIABILES:
                case CodexLatinusLexer.MUNERA:
                case CodexLatinusLexer.MAIOR:
                case CodexLatinusLexer.REDDERE:
                    doc.setCharacterAttributes(inicio, longitud, ATTR_PALABRA_CLAVE, false);
                    break;

                // Tipos de dato
                case CodexLatinusLexer.NUMERUS:
                case CodexLatinusLexer.TEXTUM:
                case CodexLatinusLexer.DECIMALIS:
                case CodexLatinusLexer.LITTERA:
                case CodexLatinusLexer.BOOL:
                    doc.setCharacterAttributes(inicio, longitud, ATTR_TIPO_DATO, false);
                    break;

                // Literales
                case CodexLatinusLexer.CADENA:
                case CodexLatinusLexer.CARACTER:
                    doc.setCharacterAttributes(inicio, longitud, ATTR_CADENA, false);
                    break;

                case CodexLatinusLexer.ENTERO:
                case CodexLatinusLexer.DECIMAL:
                    doc.setCharacterAttributes(inicio, longitud, ATTR_NUMERO, false);
                    break;

                // Comentarios
                case CodexLatinusLexer.COMENTARIO_LINEA:
                case CodexLatinusLexer.COMENTARIO_MULTILINEA:
                    doc.setCharacterAttributes(inicio, longitud, ATTR_COMENTARIO, false);
                    break;
            }
        }
    }
}
