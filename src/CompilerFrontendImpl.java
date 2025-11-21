public class CompilerFrontendImpl extends CompilerFrontend {
    public CompilerFrontendImpl() {
        super();
    }

    public CompilerFrontendImpl(boolean debug_) {
        super(debug_);
    }

    /*
     * Initializes the local field "lex" to be equal to the desired lexer.
     * The desired lexer has the following specification:
     * 
     * NUM: [0-9]*\.[0-9]+
     * PLUS: \+
     * MINUS: -
     * TIMES: \*
     * DIV: /
     * WHITE_SPACE (' '|\n|\r|\t)*
     */
    @Override
    protected void init_lexer() {
        LexerImpl l = new LexerImpl();

        // NUM: [0-9]*\.[0-9]+  -> start:0, dot:1, accept after at least one digit:2
        Automaton a_num = new AutomatonImpl();
        a_num.addState(0, true, false);
        a_num.addState(1, false, false);
        a_num.addState(2, false, true);
        // digits before dot (loop on start)
        for(char c = '0'; c <= '9'; c++) {
            a_num.addTransition(0, c, 0);
        }
        // dot
        a_num.addTransition(0, '.', 1);
        // at least one digit after dot
        for(char c = '0'; c <= '9'; c++) {
            a_num.addTransition(1, c, 2);
            a_num.addTransition(2, c, 2);
        }

        // single-character tokens
        Automaton a_plus = new AutomatonImpl();
        a_plus.addState(0, true, false);
        a_plus.addState(1, false, true);
        a_plus.addTransition(0, '+', 1);

        Automaton a_minus = new AutomatonImpl();
        a_minus.addState(0, true, false);
        a_minus.addState(1, false, true);
        a_minus.addTransition(0, '-', 1);

        Automaton a_times = new AutomatonImpl();
        a_times.addState(0, true, false);
        a_times.addState(1, false, true);
        a_times.addTransition(0, '*', 1);

        Automaton a_div = new AutomatonImpl();
        a_div.addState(0, true, false);
        a_div.addState(1, false, true);
        a_div.addTransition(0, '/', 1);

        Automaton a_lparen = new AutomatonImpl();
        a_lparen.addState(0, true, false);
        a_lparen.addState(1, false, true);
        a_lparen.addTransition(0, '(', 1);

        Automaton a_rparen = new AutomatonImpl();
        a_rparen.addState(0, true, false);
        a_rparen.addState(1, false, true);
        a_rparen.addTransition(0, ')', 1);

        // whitespace: require at least one whitespace char (treat as + to avoid zero-length tokens)
        Automaton a_ws = new AutomatonImpl();
        a_ws.addState(0, true, false);
        a_ws.addState(1, false, true);
        a_ws.addTransition(0, ' ', 1);
        a_ws.addTransition(1, ' ', 1);
        a_ws.addTransition(0, '\n', 1);
        a_ws.addTransition(1, '\n', 1);
        a_ws.addTransition(0, '\r', 1);
        a_ws.addTransition(1, '\r', 1);
        a_ws.addTransition(0, '\t', 1);
        a_ws.addTransition(1, '\t', 1);

        l.add_automaton(TokenType.NUM, a_num);
        l.add_automaton(TokenType.PLUS, a_plus);
        l.add_automaton(TokenType.MINUS, a_minus);
        l.add_automaton(TokenType.TIMES, a_times);
        l.add_automaton(TokenType.DIV, a_div);
        l.add_automaton(TokenType.WHITE_SPACE, a_ws);
        l.add_automaton(TokenType.LPAREN, a_lparen);
        l.add_automaton(TokenType.RPAREN, a_rparen);

        this.lex = l;
    }

}
