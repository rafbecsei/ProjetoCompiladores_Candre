/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package token;

/**
 *
 * @author unifewatanabe
 */
public class Token {
    
    public String tipo;
    public String lexema;
    
    public Token(String tipo, String lexema){
        this.tipo = tipo;
        this.lexema = lexema;
    }
    
    @Override
    public String toString(){
        return "<" + tipo + ", " + lexema + ">";
    }
    
}
