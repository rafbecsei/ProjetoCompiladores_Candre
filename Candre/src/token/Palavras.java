package token;

import java.text.CharacterIterator;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author unifewatanabe
 */
public class Palavras extends AFD {

    @Override
    public Token evaluate(CharacterIterator code) {
        char c = code.current();

        if (Character.isWhitespace(c) || c == CharacterIterator.DONE) {
            return null;
        }

        if (c == '\'') {
            code.next();
            StringBuilder sb = new StringBuilder();

            while (code.current() != CharacterIterator.DONE && code.current() != '\'') {
                sb.append(code.current());
                code.next();
            }

            if (code.current() == '\'') {
                code.next();
                return new Token("PALAVRA", sb.toString());
            } else {
                return new Token("ERRO", "String não fechada");
            }
        }

        if ("+-*/=(){}[],;".indexOf(c) != -1 || Character.isDigit(c)) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        while (code.current() != CharacterIterator.DONE &&
               !Character.isWhitespace(code.current()) &&
               "+-*/=(){}[],;'\"".indexOf(code.current()) == -1) {
            
            sb.append(code.current());
            code.next();
        }

        return new Token("ID", sb.toString());
    }
}
