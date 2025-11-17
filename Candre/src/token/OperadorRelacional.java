/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package token;

import java.text.CharacterIterator;

/**
 *
 * @author unifewatanabe
 */
public class OperadorRelacional extends AFD {
    @Override
    public Token evaluate(CharacterIterator code) {
        char current = code.current();

        if (current == '>') {
            if (prox(code) == '=') {
                code.next();
                code.next();
                return new Token("OP_REL", ">=");
            } else {
                code.next();
                return new Token("OP_REL", ">");
            }
        } else if (current == '<') {
            if (prox(code) == '=') {
                code.next();
                code.next();
                return new Token("OP_REL", "<=");
            } else {
                code.next();
                return new Token("OP_REL", "<");
            }
        } else if (current == '=') {
            if (prox(code) == '=') {
                code.next();
                code.next();
                return new Token("OP_REL", "==");
            }
        } else if (current == '!') {
            if (prox(code) == '=') { 
                code.next();
                code.next();
                return new Token("OP_REL", "!=");
            }
        } else if (current == CharacterIterator.DONE) {
            return new Token("EOF", "$");
        }

        return null;
    }

    private char prox(CharacterIterator code) {
        char next = code.next();
        code.previous();
        return next;
    }
}

