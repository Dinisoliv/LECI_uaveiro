grammar SafeLang;

// ─────────────────────────────────────────────
//  PARSER RULES
// ─────────────────────────────────────────────

program
    : statement* EOF
    ;

// semicolons are separators (optional on last statement — see min-01.sl)
statement
    : useStmt
    | prefixDef
    | typeDefStmt
    | unitDefStmt
    | varDeclStmt   SEMI?
    | assignStmt    SEMI?
    | writeStmt     SEMI?
    | assertStmt    SEMI?
    | appendStmt    SEMI?
    | failStmt      SEMI?
    | retryStmt     SEMI?
    | tryStmt       SEMI?
    | ifStmt        SEMI?
    | forStmt       SEMI?
    | whileStmt     SEMI?
    | untilStmt     SEMI?
    | exprStmt      SEMI?
    ;

// ── use "file.sl" ─────────────────────────────
useStmt
    : USE STRING_LIT SEMI
    ;

// ── prefix Y := 1e24: real ────────────────────
prefixDef
    : PREFIX ID ASSIGN expr COLON typeRef SEMI
    ;

// ── Type definition ───────────────────────────
//   base (no unit):   type Int8: integer[8];
//   base (unit):      type NMEC [nmec]: integer;
//   base (unit+sfx):  type Length [meter,m]: real;
//   derived:          type Velocity := Length/Time: real;
typeDefStmt
    : TYPE ID (LBRACKET ID (COMMA ID)? RBRACKET)? COLON numericBase SEMI  # baseTypeDef
    | TYPE ID ASSIGN dimExpr COLON numericBase SEMI                         # derivedTypeDef
    ;

numericBase
    : INTEGER_KW (LBRACKET intLit RBRACKET)?
    | REAL_KW    (LBRACKET intLit RBRACKET)?
    ;

// dimensional algebra — only *, /, ^ allowed
dimExpr
    : dimExpr MUL dimExpr
    | dimExpr DIV dimExpr
    | dimExpr POW intLit
    | ID
    ;

// ── unit Length [inch,in] := 0.0254*meter ─────
unitDefStmt
    : UNIT ID LBRACKET ID (COMMA ID)? RBRACKET ASSIGN expr SEMI
    ;

// ── Variable declaration ──────────────────────
//   x : integer;
//   i1 := 10: Int8;
//   i :=? integer(read "prompt") :integer;
varDeclStmt
    : ID COLON typeRef                       # declOnly
    | ID ASSIGN  expr COLON typeRef          # declAssign
    | ID ASSIGNQ expr COLON typeRef          # declAssignTry
    ;

// ── Assignment ────────────────────────────────
//   l := 10*meter;          normal assignment
//   l :=? real(...)*meter;  assignment attempt (aborts on fail)
assignStmt
    : ID ASSIGN  expr
    | ID ASSIGNQ expr
    ;

// ── Append to list: expr >> listVar ───────────
appendStmt
    : expr APPEND ID
    ;

// ── Type reference ─────────────────────────────
typeRef
    : INTEGER_KW (LBRACKET intLit RBRACKET)?
    | REAL_KW    (LBRACKET intLit RBRACKET)?
    | STRING_KW
    | BOOLEAN_KW
    | LIST_KW LBRACKET typeRef RBRACKET
    | ID
    ;

// ── writeln / write ───────────────────────────
//   writeln;                           newline only
//   writeln "text", string(v);         no parens, comma-separated
//   writeln("ERROR: overflow!");       with parens (parenthesised expr)
writeStmt
    : WRITELN exprList?
    | WRITE   exprList?
    ;

// ── assert N >= 2 ─────────────────────────────
assertStmt : ASSERT expr ;

failStmt   : FAIL  ;
retryStmt  : RETRY ;

// ── if ... then ... else ... end ──────────────
ifStmt
    : IF expr THEN block (ELSE block)? END
    ;

// ── for i := 1 to N do ... end ────────────────
forStmt
    : FOR ID ASSIGN expr TO expr DO block END
    ;

// ── while ... do ... end ──────────────────────
whileStmt
    : WHILE expr DO block END
    ;

// ── until ... do ... end ──────────────────────
untilStmt
    : UNTIL expr DO block END
    ;

// ── try ... rescue ... end ────────────────────
tryStmt
    : TRY block (RESCUE block)? END
    ;

block
    : statement*
    ;

exprStmt
    : expr
    ;

// ── Unified expression (arithmetic + boolean) ─
// Boolean ops at lowest precedence; relational above them;
// arithmetic at top. Semantic checker enforces correct types.
expr
    : <assoc=right> expr POW expr                                           # exprPow
    | (ADD | SUB) expr                                                      # exprUnary
    | expr (MUL | DIV | IDIV | IMOD) expr                                  # exprMulDiv
    | expr (ADD | SUB) expr                                                 # exprAddSub
    | expr (EQ | NEQ | LT | GT | LE | GE) expr                             # exprRel
    | NOT expr                                                              # exprNot
    | expr AND expr                                                         # exprAnd
    | expr OR  expr                                                         # exprOr
    | LPAREN expr RPAREN                                                    # exprParen
    | (INTEGER_KW | REAL_KW | STRING_KW | BOOLEAN_KW) LPAREN expr RPAREN   # exprBuiltinConv
    | ID LPAREN expr RPAREN                                                 # exprTypeConv
    | FORMAT LPAREN expr COMMA expr (COMMA STRING_LIT)? RPAREN             # exprFormat
    | READ STRING_LIT                                                       # exprRead
    | NEW LIST_KW LBRACKET typeRef RBRACKET                                 # exprNewList
    | LENGTH LPAREN expr RPAREN                                             # exprLength
    | ID LBRACKET expr RBRACKET                                             # exprListAccess
    | intLit                                                                # exprInt
    | realLit                                                               # exprReal
    | STRING_LIT                                                            # exprString
    | BOOL_LIT                                                              # exprBool
    | ID                                                                    # exprId
    ;

intLit  : INT_NUMBER ;
realLit : FLOAT_NUMBER ;

exprList
    : expr (COMMA expr)*
    ;

// ─────────────────────────────────────────────
//  LEXER RULES
// ─────────────────────────────────────────────

// === Keywords (must appear before ID rule) ===

USE        : 'use'     ;
TYPE       : 'type'    ;
UNIT       : 'unit'    ;
PREFIX     : 'prefix'  ;

INTEGER_KW : 'integer' ;
REAL_KW    : 'real'    ;
STRING_KW  : 'string'  ;
BOOLEAN_KW : 'boolean' ;
LIST_KW    : 'list'    ;

NEW        : 'new'     ;
LENGTH     : 'length'  ;
FORMAT     : 'format'  ;
// WRITELN before WRITE so 'writeln' is never tokenised as WRITE + 'ln'
WRITELN    : 'writeln' ;
WRITE      : 'write'   ;
READ       : 'read'    ;

IF         : 'if'      ;
THEN       : 'then'    ;
ELSE       : 'else'    ;
END        : 'end'     ;
FOR        : 'for'     ;
TO         : 'to'      ;
DO         : 'do'      ;
WHILE      : 'while'   ;
UNTIL      : 'until'   ;
TRY        : 'try'     ;
RESCUE     : 'rescue'  ;
RETRY      : 'retry'   ;
FAIL       : 'fail'    ;
ASSERT     : 'assert'  ;

AND        : 'and'     ;
OR         : 'or'      ;
NOT        : 'not'     ;

BOOL_LIT   : 'true' | 'false' ;

// === Operators — longer tokens first ===

ASSIGNQ : ':=?' ;   // attempt assign — before ASSIGN
ASSIGN  : ':='  ;   // assign         — before COLON
APPEND  : '>>'  ;   // list append    — before GT
GE      : '>='  ;   // before GT
LE      : '<='  ;   // before LT
NEQ     : '<>'  ;   // not-equal      — before LT and GT
IDIV    : '//'  ;   // integer div    — before DIV
IMOD    : '\\\\'  ; // remainder: matches \\ in source (2 backslashes)

GT      : '>'   ;
LT      : '<'   ;
EQ      : '='   ;   // equality comparison (not assignment)
ADD     : '+'   ;
SUB     : '-'   ;
MUL     : '*'   ;
DIV     : '/'   ;
POW     : '^'   ;

COLON    : ':'  ;
SEMI     : ';'  ;
COMMA    : ','  ;
LPAREN   : '('  ;
RPAREN   : ')'  ;
LBRACKET : '['  ;
RBRACKET : ']'  ;

// === Numeric literals ===
// FLOAT_NUMBER must come before INT_NUMBER
// Handles: 1.4  0.3e10  1.4e10  1.4e-10  .5e3
FLOAT_NUMBER
    : [0-9]+ '.' [0-9]* ([eE][+\-]?[0-9]+)?
    | '.'     [0-9]+     ([eE][+\-]?[0-9]+)?
    | [0-9]+              [eE][+\-]?[0-9]+
    ;

INT_NUMBER : [0-9]+ ;

STRING_LIT : '"' (~["\r\n] | '\\"')* '"' ;

// === Identifiers (after all keywords) ===
ID : [a-zA-Z_][a-zA-Z0-9_]* ;

// === Whitespace and comments ===
// FIX 1: .sl files use # for line comments, not //
// FIX 2: .sl files use ##...## for block comments, not /* */
// BLOCK_COMMENT must be defined before LINE_COMMENT so ## is matched
// as a block-comment opener before two # line comments.
BLOCK_COMMENT : '##' .*? '##' -> skip ;
LINE_COMMENT  : '#' ~[\r\n]*  -> skip ;
WS            : [ \t\r\n]+    -> skip ;