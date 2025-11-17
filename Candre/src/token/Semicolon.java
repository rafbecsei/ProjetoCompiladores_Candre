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
public class Semicolon extends AFD {
    @Override
    public Token evaluate(CharacterIterator code) {
        if (code.current() == ';') {
            code.next();
            return new Token("SEMICOLON", ";");
        }
        return null;
    }
}
