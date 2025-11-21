
public class ParserImpl extends Parser {

    /*
     * Implements a recursive-descent parser for the following CFG:
     * 
     * T -> F AddOp T              { if ($2.type == TokenType.PLUS) { $$ = new PlusExpr($1,$3); } else { $$ = new MinusExpr($1, $3); } }
     * T -> F                      { $$ = $1; }
     * F -> Lit MulOp F            { if ($2.type == TokenType.Times) { $$ = new TimesExpr($1,$3); } else { $$ = new DivExpr($1, $3); } }
     * F -> Lit                    { $$ = $1; }
     * Lit -> NUM                  { $$ = new FloatExpr(Float.parseFloat($1.lexeme)); }
     * Lit -> LPAREN T RPAREN      { $$ = $2; }
     * AddOp -> PLUS               { $$ = $1; }
     * AddOp -> MINUS              { $$ = $1; }
     * MulOp -> TIMES              { $$ = $1; }
     * MulOp -> DIV                { $$ = $1; }
     */
    @Override
    public Expr do_parse() throws Exception {
        Expr res = parseT();
        if (tokens != null) {
            throw new Exception("Extra tokens after parsing: " + tokens.elem.lexeme);
        }
        return res;
    }

    private Expr parseT() throws Exception {
        Expr f = parseF();
        if (peek(TokenType.PLUS, 0)) {
            consume(TokenType.PLUS);
            Expr t = parseT();
            return new PlusExpr(f, t);
        } else if (peek(TokenType.MINUS, 0)) {
            consume(TokenType.MINUS);
            Expr t = parseT();
            return new MinusExpr(f, t);
        } else {
            return f;
        }
    }

    private Expr parseF() throws Exception {
        Expr lit = parseLit();
        if (peek(TokenType.TIMES, 0)) {
            consume(TokenType.TIMES);
            Expr f = parseF();
            return new TimesExpr(lit, f);
        } else if (peek(TokenType.DIV, 0)) {
            consume(TokenType.DIV);
            Expr f = parseF();
            return new DivExpr(lit, f);
        } else {
            return lit;
        }
    }

    private Expr parseLit() throws Exception {
        if (peek(TokenType.NUM, 0)) {
            Token t = consume(TokenType.NUM);
            return new FloatExpr(Float.parseFloat(t.lexeme));
        } else if (peek(TokenType.LPAREN, 0)) {
            consume(TokenType.LPAREN);
            Expr inner = parseT();
            consume(TokenType.RPAREN);
            return inner;
        } else {
            throw new Exception("Parsing error on token: " + (tokens == null ? "<null>" : tokens.elem.lexeme));
        }
    }

}
