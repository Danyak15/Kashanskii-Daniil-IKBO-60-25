grammar Config;

config
    : declaration* EOF
    ;

declaration
    : 'def' NAME '=' value ';'
    ;

value
    : NUMBER
    | STRING
    | dictionary
    | expression
    ;

dictionary
    : '{' entry* '}'
    ;

entry
    : NAME '->' value '.'
    ;

expression
    : '![' expressionItem+ ']'
    ;

expressionItem
    : NUMBER
    | STRING
    | NAME
    | expression
    | '+'
    | '-'
    | 'print()'
    | 'ord()'
    ;

NAME
    : [_a-zA-Z] [_a-zA-Z0-9]*
    ;

NUMBER
    : [0-9]+
    ;

STRING
    : '"' ('\\' . | ~["\\\r\n])* '"'
    ;

COMMENT
    : '#=' .*? '=#' -> skip
    ;

WS
    : [ \t\r\n]+ -> skip
    ;