package parser;
import java.util.List;
import token.Token;
import IDE.IDE;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JTextArea;
import ast.Node;
import ast.Tree;

public class Parser {

    List<Token> tokens;
    Token token;
    private JTextArea output;
    private Map<String, Integer> tabelaSimbolos = new HashMap<>();
    private int cont;

    private Tree ast;
    private Node root;

    public Parser(List<Token> tokens, JTextArea output) {
        this.tokens = tokens;
        this.output = output;

        this.root = new Node("PROGRAM");
        this.ast = new Tree(root);
    }
    
    public void mainVoid() {
        main();
    }
    
    public Tree main() {
        try {
            cont = 0;
            header();
            token = getNextToken();

            if (comando(root) && matchT("EOF")) {
                footer();
                System.out.println("correto - programa completo");
                ast.printTree();
                return ast;
            } else {
                erro("\nErro: codigo incompleto");
            }
        } catch (ErroSintaticoException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    public Token getNextToken() {
        if (tokens.size() > 0)
            return tokens.remove(0);
        return null;
    }

    private void erro(String regra) {
        output.append("\n============================" + regra + "\n============================\n");
        throw new ErroSintaticoException("\n============================" + regra + "\n============================\n");
    }

// ================= EXPRESSAO ==================

    private boolean expressao(Node parent) {
        Node n = parent.addNode("EXPRESSAO");
        if (termo(n) && expressao_linha(n))
            return true;
        erro("\nErro em expressao: esperando termo invalido");
        return false;
    }

    private boolean expressao() { return expressao(root); }

    private boolean expressao_linha(Node parent) {
        if (matchL("+", "+", parent) || matchL("-", "-", parent)) {
            if (termo(parent) && expressao_linha(parent))
                return true;
            erro("expressao_linha");
            return false;
        }
        return true;
    }

    private boolean expressao_linha() { return expressao_linha(root); }

    private boolean termo(Node parent) {
        Node n = parent.addNode("TERMO");
        if (fator(n) && termo_linha(n))
            return true;
        erro("termo");
        return false;
    }

    private boolean termo() { return termo(root); }

    private boolean termo_linha(Node parent) {
        if (matchL("*", "*", parent) || matchL("/", "/", parent)) {
            if (fator(parent) && termo_linha(parent))
                return true;
            erro("termo_linha");
            return false;
        }
        return true;
    }

    private boolean termo_linha() { return termo_linha(root); }

    private boolean fator(Node parent) {
        Node n = parent.addNode("FATOR");

        if (matchT("ID", token.lexema, n)
                || matchT("NUM_INT", token.lexema, n)
                || matchT("NUM_DEC", token.lexema, n)
                || matchT("PALAVRA", ("\"" + token.lexema + "\""), n)) {
            return true;
        }

        if (matchT("AP", "(", n)) {
            if (expressao(n) && matchT("FP", ")", n))
                return true;

            erro("Esperado ')' para fechar o parêntese em fator");
        }

        erro("Esperado ID, NUM_INT, NUM_DEC ou PALAVRA em fator");
        return false;
    }

    private boolean fator() { return fator(root); }

// ================= ATRIBUICAO ==================

    private boolean atribuicao(Node parent) {
        Node n = parent.addNode("ATRIBUICAO");

        if (matchT("ID", token.lexema, n)
                && matchT("OP_ATR", "=", n)
                && expressao(n)) {
            return true;
        }
        return false;
    }

    private boolean atribuicao() { return atribuicao(root); }

// ================= DECLARACAO ==================

    private boolean declaracao_int(Node parent) {
        Node n = parent.addNode("DECL_INT");
        String nomeVar = tokens.get(0).lexema;

        if (matchT("RESERVADA_INT", "int ", n)
                && matchT("ID", nomeVar, n)
                && matchT("OP_ATR", "=", n)
                && expressao(n)
                && matchT("SEMICOLON", ";", n)) {

            tabelaSimbolos.put(nomeVar, 1);
            return true;
        }

        erro("Erro: declaracao int incorreta");
        return false;
    }

    private boolean declaracao_dec(Node parent) {
        Node n = parent.addNode("DECL_DEC");
        String nomeVar = tokens.get(0).lexema;

        if (matchT("RESERVADA_DECIMAL", "double ", n)
                && matchT("ID", nomeVar, n)
                && matchT("OP_ATR", "=", n)
                && expressao(n)
                && matchT("SEMICOLON", ";", n)) {

            tabelaSimbolos.put(nomeVar, 2);
            return true;
        }

        erro("Erro: declaracao decimal incorreta");
        return false;
    }

    private boolean declaracao_string(Node parent) {
        Node n = parent.addNode("DECL_STR");
        String nomeVar = tokens.get(0).lexema;

        if (matchT("RESERVADA_STRING", "String ", n)
                && matchT("ID", nomeVar, n)
                && matchT("OP_ATR", "=", n)
                && matchT("PALAVRA", ("\"" + token.lexema + "\""), n)
                && matchT("SEMICOLON", ";", n)) {

            tabelaSimbolos.put(nomeVar, 3);
            return true;
        }

        erro("Erro: declaracao string incorreta");
        return false;
    }

    private boolean imprimir(Node parent) {
        Node n = parent.addNode("PRINT");
        if (matchL("imp", "System.out.println", n) && matchT("AP", "(", n)) {
            if (token.tipo.equals("ID") || token.tipo.equals("NUM_INT") || token.tipo.equals("NUM_DEC") || token.tipo.equals("AP")) {
                if (expressao(n) && matchT("FP", ")", n) && matchT("SEMICOLON", ";", n))
                    return true;
            } else if (token.tipo.equals("PALAVRA")) {
                if (matchT("PALAVRA", ("\"" + token.lexema + "\""), n)
                        && matchT("FP", ")", n)
                        && matchT("SEMICOLON", ";", n))
                    return true;
            }
        }
        erro("\nErro: impressao estruturada de forma incorreta");
        return false;
    }

    private boolean scan(Node parent) {
        Node n = parent.addNode("SCAN");
        if (cont < 1){
            cont = cont + 1;
            if (matchL("ler", "Scanner sc = new Scanner(System.in);\n", n) && matchT("AP", n)) {

                String nomeVar = token.lexema;
                Integer tipo = tabelaSimbolos.get(nomeVar);

                if (tipo == null)
                    erro("\nErro: variavel '" + nomeVar + "' usada antes de ser declarada");

                switch (tipo) {
                    case 1:
                        if (matchT("ID", token.lexema + " = sc.nextInt()", n)
                                && matchT("FP", "", n)
                                && matchT("SEMICOLON", ";", n))
                            return true;
                    case 2:
                        if (matchT("ID", token.lexema + " = sc.nextDouble()", n)
                                && matchT("FP", n)
                                && matchT("SEMICOLON", ";", n))
                            return true;
                    case 3:
                        if (matchT("ID", token.lexema + " = sc.nextLine()", n)
                                && matchT("FP", n)
                                && matchT("SEMICOLON", ";", n))
                            return true;
                }
                return true;
            }
        
        }
        
        else {
            if (matchL("ler", "", n) && matchT("AP", n)) {

                String nomeVar = token.lexema;
                Integer tipo = tabelaSimbolos.get(nomeVar);

                if (tipo == null)
                    erro("\nErro: variavel '" + nomeVar + "' usada antes de ser declarada");

                switch (tipo) {
                    case 1:
                        if (matchT("ID", token.lexema + " = sc.nextInt()", n)
                            && matchT("FP", "", n)
                            && matchT("SEMICOLON", ";", n))
                            return true;
                    case 2:
                        if (matchT("ID", token.lexema + " = sc.nextDouble()", n)
                            && matchT("FP", n)
                            && matchT("SEMICOLON", ";", n))
                            return true;
                    case 3:
                        if (matchT("ID", token.lexema + " = sc.nextLine()", n)
                            && matchT("FP", n)
                            && matchT("SEMICOLON", ";", n))
                            return true;
                }
                    return true;
                }
        }

        erro("\nErro: leitura estruturada incorretamente");
        return false;
    }

// ================= ESTRUTURACAO ==================

    private boolean cond(Node parent) {
        Node n = parent.addNode("CONDICAO");

        if (matchT("ID", token.lexema, n)
                && op_rel(n)
                && valor(n))
            return true;

        erro("\nErro: condicao estruturada incorretamente");
        return false;
    }

    private boolean op_rel(Node parent) {
        Node n = parent.addNode("OP_REL");

        if (matchL(">", ">", n)
                || matchL("<", "<", n)
                || matchL(">=", ">=", n)
                || matchL("<=", "<=", n)
                || matchL("==", "==", n)
                || matchL("!=", "!=", n))
            return true;

        erro("\nErro: operador relacional nao identificado");
        return false;
    }

    private boolean valor(Node parent) {
        Node n = parent.addNode("VALOR");

        if (matchT("ID", token.lexema, n)
                || matchT("NUM_INT", token.lexema, n)
                || matchT("NUM_DEC", token.lexema, n))
            return true;

        erro("\nErro: valor nao identificado");
        return false;
    }

    private boolean else_opcional(Node parent) {
        Node n = parent.addNode("ELSE");
        if (matchL("sen", "else ", n)) {
            if (stmt(n))
                return true;
            erro("\nErro: 'else' estruturado incorretamente");
            return false;
        }
        return true;
    }

    private boolean if_stmt(Node parent) {
        Node n = parent.addNode("IF");
        if (matchL("se", "if ", n)
                && matchT("AP", "(", n)
                && cond(n)
                && matchT("FP", ")", n)
                && stmt(n)
                && else_opcional(n))
            return true;

        erro("\nErro: condicao estruturada incorretamente");
        return false;
    }

    private boolean for_stmt(Node parent) {
        Node n = parent.addNode("FOR");

        if (matchL("para", "for", n)
                && matchT("AP", "(", n)
                && atribuicao(n)
                && matchT("SEMICOLON", ";", n)
                && cond(n)
                && matchT("SEMICOLON", ";", n)
                && atribuicao(n)
                && matchT("FP", ")", n)
                && stmt(n))
            return true;

        erro("\nErro: laço 'para' estruturado incorretamente");
        return false;
    }

    private boolean while_stmt(Node parent) {
        Node n = parent.addNode("WHILE");

        if (matchL("enqt", "while", n)
                && matchT("AP", "(", n)
                && cond(n)
                && matchT("FP", ")", n)
                && stmt(n))
            return true;

        erro("\nErro: laço 'enquanto' estruturado incorretamente");
        return false;
    }

    private boolean stmt(Node parent) {
        Node n = parent.addNode("STMT");

        if (matchT("AC", "{", n)) {
            if (comando(n) && matchT("FC", "}", n))
                return true;

            erro("\nErro: comando estruturado incorretamente");
            return false;
        }

        erro("\nErro: comando estruturado incorretamente");
        return false;
    }

    private boolean comando(Node parent) {

        if (token != null && token.tipo.equals("ID")) {
            if (atribuicao(parent) && matchT("SEMICOLON", ";", parent) && comando(parent))
                return true;
            return false;
        }

        if (token != null && token.lexema.equals("imp")) {
            if (imprimir(parent) && comando(parent))
                return true;
            return false;
        }

        if (token != null && token.lexema.equals("ler")) {
            if (scan(parent) && comando(parent))
                return true;
            return false;
        }

        if (token != null && token.lexema.equals("se")) {
            if (if_stmt(parent) && comando(parent))
                return true;
            return false;
        }

        if (token != null && token.lexema.equals("para")) {
            if (for_stmt(parent) && comando(parent))
                return true;
            return false;
        }

        if (token != null && token.lexema.equals("enqt")) {
            if (while_stmt(parent) && comando(parent))
                return true;
            return false;
        }

        if (token != null && (token.tipo.equals("RESERVADA_INT")
                || token.tipo.equals("RESERVADA_DECIMAL")
                || token.tipo.equals("RESERVADA_STRING"))) {

            if (token.tipo.equals("RESERVADA_INT")) {
                if (declaracao_int(parent) && comando(parent))
                    return true;
                return false;
            } else if (token.tipo.equals("RESERVADA_DECIMAL")) {
                if (declaracao_dec(parent) && comando(parent))
                    return true;
            } else {
                if (declaracao_string(parent) && comando(parent))
                    return true;
            }
            return false;
        }

        return true;
    }


// ================= MATCHERS ==================

    private boolean matchT(String tipo, String newcode, Node node) {
        if (token.tipo.equals("AP") && !token.lexema.equals("(")){
            erro("\nErro: parenteses nao aberto");
        }
        if (token.tipo.equals("FP") && !token.lexema.equals(")")){
            erro("\nErro: parenteses nao fechado");
        }
        if (token != null && token.tipo.equals(tipo)) {
            traduz(newcode);
            node.addNode(token.lexema);
            token = getNextToken();
            return true;
        }
        return false;
    }

    private boolean matchL(String lexema, String newcode, Node node) {
        if (token != null && token.lexema.equals(lexema)) {
            traduz(newcode);
            node.addNode(token.lexema);
            token = getNextToken();
            return true;
        }
        return false;
    }

    private boolean matchT(String tipo, Node node) {
        if (token.tipo.equals("AP") && !token.lexema.equals("(")){
            erro("\nErro: parenteses nao aberto");
        }
        if (token.tipo.equals("FP") && !token.lexema.equals(")")){
            erro("\nErro: parenteses nao fechado");
        }
        if (token != null && token.tipo.equals(tipo)) {
            node.addNode(token.lexema);
            token = getNextToken();
            return true;
        }
        return false;
    }

    private boolean matchL(String lexema, Node node) {
        if (token != null && token.lexema.equals(lexema)) {
            node.addNode(token.lexema);
            token = getNextToken();
            return true;
        }
        return false;
    }

    private boolean matchT(String tipo) {
        if (token.tipo.equals("AP") && !token.lexema.equals("(")){
            erro("\nErro: parenteses nao aberto");
        }
        if (token.tipo.equals("FP") && !token.lexema.equals(")")){
            erro("\nErro: parenteses nao fechado");
        }
        if (token != null && token.tipo.equals(tipo)) {
            token = getNextToken();
            return true;
        }
        return false;
    }

    private boolean matchL(String lexema) {
        if (token != null && token.lexema.equals(lexema)) {
            token = getNextToken();
            return true;
        }
        return false;
    }

// ================= RESTOS ==================

    private void traduz(String code) {
        if (code.equals("{")) {
            output.append("{\n");
            System.out.print("{\n");
        } else if (code.equals("}")) {
            output.append("}\n");
            System.out.print("}\n");
        } else if (code.trim().equals(";")) {
            output.append(";\n");
            System.out.print(";\n");
        } else {
            output.append(code + " ");
            System.out.print(code + " ");
        }
    }

    private void header() {
        output.append("import java.util.Scanner;\n\npublic class Code {\npublic static void main(String[] args) {\n");
    }

    private void footer() {
        output.append("}\n}");
    }

    public class ErroSintaticoException extends RuntimeException {
        public ErroSintaticoException(String mensagem) {
            super(mensagem);
        }
    }
}
