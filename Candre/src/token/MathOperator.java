/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package token;

import java.text.CharacterIterator;


public class MathOperator extends AFD {
    @Override
    public Token evaluate(CharacterIterator code){
        switch (code.current()) {
            case '+':
                code.next();
                return new Token("EXP", "+");

            case '-':
                code.next();
                return new Token("EXP", "-");

            case '*':
                code.next();
                return new Token("TERM", "*");

            case '/':
                code.next();
                return new Token("TERM", "/");
                
            case '(':
                code.next();
                return new Token("AP", "(");
                
            case ')':
                code.next();
                return new Token("FP", ")");
                
            case '{':
                code.next();
                return new Token("AC", "{");
                
            case '}':
                code.next();
                return new Token("FC", "}");

            case CharacterIterator.DONE:
                return new Token("EOF", "$");

            default:
                return null;
        }
    }
}
