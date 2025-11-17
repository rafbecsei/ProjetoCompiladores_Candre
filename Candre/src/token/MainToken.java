/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package token;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import parser.Parser;
import IDE.IDE;
/**
 *
 * @author unifewatanabe
 */

public class MainToken {
    public static void main(String[] args) {
        try {
            IDE janela = new IDE();
            janela.setVisible(true);
//            Path caminho = Path.of("src/token/teste.txt");
//
//            String code = Files.readString(caminho);
//
//            Lexer lexer = new Lexer(code);
//            List<Token> tokens = lexer.getTokens();
//
//            for (Token t : tokens) {
//                System.out.println(t);
//            }
//            
//            Parser parser = new Parser(tokens);
//            parser.main();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}