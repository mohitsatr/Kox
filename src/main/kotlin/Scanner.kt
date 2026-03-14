class Scanner(
    private val source: String,
    private val tokens: MutableList<Token> = mutableListOf(),
    private var start: Int = 0,
    private var current: Int = 0,
    private var line: Int = 1
) {

    fun scanTokens(): MutableList<Token> {
        while (!isAtEnd()) {
            start = current
            scanToken()
        }
        tokens.add(Token(TokenType.EOF, "", null, line))

        return tokens
    }

    /** Lookahead, one character for now */
    private fun peek(): Char =
       if (isAtEnd()) '\u0000' else source[current]

    private fun isAtEnd(): Boolean =
        current > source.lastIndex

    private fun string() {
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++
            advance()
        }
        if (isAtEnd()) {
            Kox.error(line, "Unterminated String.")
        }

        advance()

        val value = source.substring(start + 1, current - 1)
        addToken(TokenType.STRING, value)
    }

    fun advance(): Char = source[current++]

    private fun checkDigit(c: Char): Boolean = c in '0'..'9'

    private fun ScanNumber() {
        while (checkDigit(peek())) advance()

        if (peek() == '.' && checkDigit(peekNext())) {
            advance()
        }

        while (checkDigit(peek())) advance()

        addToken(TokenType.NUMBER, source.substring(start, current)) // double
    }

    fun peekNext(): Char {
        if (current + 1 >= source.lastIndex) return '\u0000'
        return source[current + 1]
    }

    fun scanToken() {
        when (val c = source[current++]) {
            '(' -> addToken(TokenType.LEFT_PAREN)
            ')' -> addToken(TokenType.RIGHT_PAREN)
            '{' -> addToken(TokenType.LEFT_BRACE)
            '}' -> addToken(TokenType.RIGHT_BRACE)
            ',' -> addToken(TokenType.COMMA)
            '.' -> addToken(TokenType.DOT)
            '-' -> addToken(TokenType.MINUS)
            '+' -> addToken(TokenType.PLUS)
            ';' -> addToken(TokenType.SEMICOLON)
            '*' -> addToken(TokenType.STAR)
            '!' -> addToken(if (match('=')) TokenType.BANG_EQUAL else TokenType.BANG)
            '=' -> addToken(if (match('=')) TokenType.EQUAL_EQUAL else TokenType.EQUAL)
            '<' -> addToken(if (match('=')) TokenType.LESS_EQUAL else TokenType.LESS)
            '>' -> addToken(if (match('=')) TokenType.GREATER_EQUAL else TokenType.GREATER)
            '/' -> {
                if (match('/')) {
                    while (peek() != '\n' && !isAtEnd()) {
                        advance()
                    }
                }
                else {
                    addToken(TokenType.SLASH)
                }
            }
            ' ', '\r', '\t' -> {}
            '\n' -> line++
            '"' -> string()

            else ->
                if (checkDigit(c)) {
                    ScanNumber()
                }
                else if (isAlpha(c)) {
                    identifier()
                }
                else {
                    Kox.error(line, "expected character.")
                }
        }
    }

    fun identifier() {
        while (isAlphaNumeric(peek())) advance()

        val text = source.substring(start, current)
        var type = keywords[text]
        if (type == null) {
            type = TokenType.IDENTIFIER
        }
        addToken(type)
    }

    fun isAlpha(c: Char): Boolean = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';

    fun isAlphaNumeric(c: Char): Boolean = isAlpha(c) || checkDigit(c)

    fun addToken(type: TokenType) {
        val text = source.substring(start, current)
        tokens.add(Token(type, text, null, line))
    }

    fun addToken(type: TokenType, literal: Any) {
        val text = source.substring(start, current)
        tokens.add(Token(type, text, literal, line))
    }

    fun match(expected: Char): Boolean {
        if (current > source.lastIndex) return false
        if (source[current] != expected) return false

        current++
        return true
    }

    companion object {

        val keywords = mapOf(
            "and" to TokenType.AND,
            "class" to TokenType.CLASS,
            "else" to TokenType.ELSE,
            "false" to TokenType.FALSE,
            "for" to TokenType.FOR,
            "fun" to TokenType.FUN,
            "if" to TokenType.IF,
            "nil" to TokenType.NIL,
            "or" to TokenType.OR,
            "print" to TokenType.PRINT,
            "this" to TokenType.THIS,
            "true" to TokenType.TRUE,
            "var" to TokenType.VAR,
            "while" to TokenType.WHILE
        )
    }
}
