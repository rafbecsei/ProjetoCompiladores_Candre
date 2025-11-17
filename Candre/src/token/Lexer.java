/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package token;
import java.text.CharacterIterator;
import java.text.StringCharacterIterator;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author unifewatanabe
 */
public class Lexer {
    private List<Token> tokens;
    private List<AFD> afds;
    private CharacterIterator code;

    public Lexer(String code) {
        tokens = new ArrayList<>();
        this.code = new StringCharacterIterator(code);
        afds = new ArrayList<>();
        afds.add(new PalavrasReservadas());
        afds.add(new OperadorRelacional());
        afds.add(new Palavras());
        afds.add(new Numeros());
        afds.add(new MathOperator());
        afds.add(new OperadorAtribuicao());
        afds.add(new Semicolon());
    }
    
    public void skipWhiteSpace(){
        while(code.current() == ' ' || code.current() == '\n' || code.current() == '\r'){
            code.next();
        } 
    }
    
    private void error(){
        throw new RuntimeException("Error: token nao reconhecido: " + code.current());
    }
    
    public Token searchNextToken(){
        int pos = code.getIndex();
        for(AFD afd: afds){
            Token t = afd.evaluate(code);
            if (t != null) return t;
            code.setIndex(pos);
        }
        
        return null;
    }
    
    public List<Token> getTokens(){
        Token t;
        do{
            skipWhiteSpace();
            t = searchNextToken();
            if(t == null) error();
            tokens.add(t);
        }while(!t.tipo.equals("EOF"));
        return tokens;
    }
}
