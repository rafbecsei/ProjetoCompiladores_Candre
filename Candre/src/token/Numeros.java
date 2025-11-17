/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package token;

import java.text.CharacterIterator;

/**
 *
 * @author victo
 */
public class Numeros extends AFD {
    @Override
    public Token evaluate(CharacterIterator code) {
        char c = code.current();
        
        if (!Character.isDigit(c)) {
            return null;
        }

        StringBuilder sb = new StringBuilder();

        while (Character.isDigit(code.current())) {
            sb.append(code.current());
            code.next();
        }

        if (code.current() == '.') {
            sb.append('.');
            code.next();

            if (!Character.isDigit(code.current())) {
                throw new RuntimeException("Erro lexico: número decimal inválido (ponto sem dígitos após): " + sb.toString());
            }

            while (Character.isDigit(code.current())) {
                sb.append(code.current());
                code.next();
            }

            return new Token("NUM_DEC", sb.toString());
        }

        return new Token("NUM_INT", sb.toString());
    }
}
