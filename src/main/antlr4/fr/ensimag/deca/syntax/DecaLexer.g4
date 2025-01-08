lexer grammar DecaLexer;

options {
   language=Java;
   // Tell ANTLR to make the generated lexer class extend the
   // the named class, which is where any supporting code and
   // variables will be placed.
   superClass = AbstractDecaLexer;
}

@members {
}

// Deca lexer rules.

// Fragments
fragment LETTER: 'a' .. 'z' | 'A' .. 'Z';
fragment DIGIT: '0' .. '9';
fragment DIGITX: DIGIT | 'a' .. 'f' | 'A' .. 'F';
fragment NUM: DIGIT+;
fragment NUMX: DIGITX+;
fragment DEC: NUM '.' NUM;
fragment FLOATDEC: (DEC | DEC EXP) ('F' | 'f' | /* epsilon */);
fragment FLOATX: ('0x' | '0X') NUMX '.' NUMX ('P' | 'p') SIGN NUM ('F' | 'f' | /* epsilon */);
fragment STRING_CAR: ~('"' | '\\' | '\n');
fragment SIGN: '+' | '-' | /* epsilon */;
fragment EXP: ('e' | 'E') SIGN NUM;
fragment FILENAME: (LETTER | DIGIT | '.' | '-' | '_')+;

// Symboles
OBRACE: '{';
CBRACE: '}';
OPARENT: '(';
CPARENT: ')';
SEMI: ';';
COMMA: ',';
EQUALS: '=';

PLUS: '+';
MINUS: '-';
TIMES: '*';
SLASH: '/';
PERCENT: '%';
EXCLAM: '!';
DOT: '.';
OR: '||';
AND: '&&';
EQEQ: '==';
NEQ: '!=';
LEQ: '<=';
GEQ: '>=';
LT: '<';
GT: '>';

INT: DIGIT+;
FLOAT: FLOATX | FLOATDEC;

// Mots réservés du langage (while, if, etc.)
READINT: 'readInt';
READFLOAT: 'readFloat';
NEW: 'new';
ASM: 'asm';
TRUE: 'true';
THIS: 'this';
NULL: 'null';
FALSE: 'false';
CLASS: 'class';
EXTENDS: 'extends';
PROTECTED: 'protected';

PRINT: 'print';
PRINTX: 'printx';
PRINTLN: 'println';
PRINTLNX: 'printlnx';
WHILE: 'while';
RETURN: 'return';
INSTANCEOF: 'instanceof';
IF: 'if';
ELSE: 'else';

INCLUDE: '#include' (' ')*'"' FILENAME '"' {
    doInclude(getText());
};

// Identificateurs (doit-être APRÈS les mots réservés)
IDENT: (LETTER | '$' | '_')(LETTER | DIGIT | '$' | '_')*;

// Chaînes de caractères
STRING: '"' (STRING_CAR | '\\"' | '\\\\')* '"';
MULTI_LINE_STRING: '"' (STRING_CAR | '\n' | '\\"' | '\\\\')* '"';

// Commentaires
COMMENT: '//' ~('\r' | '\n')* {skip();};
MULTILINE_COMMENT: '/*' .*? '*/' {skip();};

// Whitespaces (repris de la calculatrice)
WS: (' ' | '\t' | '\r' | '\n') {skip();};

// ToDo: lever erreur custom si aucune règle n'est choisie ?
