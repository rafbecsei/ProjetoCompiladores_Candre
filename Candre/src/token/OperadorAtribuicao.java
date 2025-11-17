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


public class OperadorAtribuicao extends AFD {
    @Override
    public Token evaluate(CharacterIterator code){
        switch (code.current()) {
            case '=':
                code.next();
                return new Token("OP_ATR", "=");

            default:
                return null;
        }
    }
}


