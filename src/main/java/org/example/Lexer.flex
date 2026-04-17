package org.example;

import java_cup.runtime.*;

%%

// Opciones de JFlex
%class Lexer
%unicode
%cup
%line
%column
%public

%{
    // Funciones para crear los "tokens" que enviaremos a CUP
    private Symbol symbol(int type) {
        return new Symbol(type, yyline, yycolumn);
    }

    private Symbol symbol(int type, Object value) {
        return new Symbol(type, yyline, yycolumn, value);
    }
%}

// --- MACROS  ---
LineTerminator = \r|\n|\r\n
WhiteSpace     = {LineTerminator} | [ \t\f]

// Un string en JSON empieza con comilla, tiene caracteres, y termina con comilla
StringLiteral  = \"([^\"\\]|\\.)*\"

// Un número en JSON
NumberLiteral  = -?[0-9]+(\.[0-9]+)?([eE][+-]?[0-9]+)?

%%

// --- REGLAS LÉXICAS ---

// 1. Palabras reservadas de JSON
"true"         { return symbol(sym.TRUE, Boolean.TRUE); }
"false"        { return symbol(sym.FALSE, Boolean.FALSE); }
"null"         { return symbol(sym.NULL); }

// 2. Símbolos de estructura
"{"            { return symbol(sym.LLAVE_A); }
"}"            { return symbol(sym.LLAVE_C); }
"["            { return symbol(sym.CORCHETE_A); }
"]"            { return symbol(sym.CORCHETE_C); }
","            { return symbol(sym.COMA); }
":"            { return symbol(sym.DOS_PUNTOS); }

// 3. Tipos de datos (Cadenas y Números)
{StringLiteral} {
    // Quitamos las comillas del principio y el final para guardar solo el texto
    String texto = yytext().substring(1, yytext().length() - 1);
    return symbol(sym.STRING, texto);
}

{NumberLiteral} { return symbol(sym.NUMBER, yytext()); }

// 4. Ignorar espacios en blanco
{WhiteSpace}   { /* No hacemos nada, los ignoramos */ }

// 5. Manejo de errores (Si encuentra un carácter que no pertenece a JSON)
[^]            { System.err.println("Error Léxico: Carácter no válido '" + yytext() + "' en línea " + yyline); }