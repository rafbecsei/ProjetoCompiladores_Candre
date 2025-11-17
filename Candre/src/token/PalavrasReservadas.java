package token;

import java.text.CharacterIterator;

public class PalavrasReservadas extends AFD {
    @Override
    public Token evaluate(CharacterIterator code) {
        StringBuilder sb = new StringBuilder();

        if (Character.isDigit(code.current())) {
            sb.append(code.current());
            code.next();

            if (Character.isLetter(code.current()) || code.current() == '_') {
                while (Character.isLetterOrDigit(code.current()) || code.current() == '_') {
                    sb.append(code.current());
                    code.next();
                }
                throw new RuntimeException("Erro lexico: identificador nao pode começar com numero -> " + sb.toString());
            }
            return null;
        }

        if (!(Character.isLetter(code.current()) || code.current() == '_')) {
            return null;
        }
        sb.append(code.current());
        code.next();

        while (Character.isLetterOrDigit(code.current()) || code.current() == '_') {
            sb.append(code.current());
            code.next();
        }

        String palavra = sb.toString();

        switch (palavra) {
            case "para": return new Token("RESERVADA_FOR", palavra);
            case "enqt": return new Token("RESERVADA_WHILE", palavra);
            case "se": return new Token("RESERVADA_IF", palavra);
            case "sen": return new Token("RESERVADA_ELSE", palavra);
            case "int": return new Token("RESERVADA_INT", palavra);
            case "dec": return new Token("RESERVADA_DECIMAL", palavra);
            case "plv": return new Token("RESERVADA_STRING", palavra);
            case "imp": return new Token("RESERVADA_PRINT", palavra);
            case "ler": return new Token("RESERVADA_SCAN", palavra);
            default: return new Token("ID", palavra);
        }
    }
}
