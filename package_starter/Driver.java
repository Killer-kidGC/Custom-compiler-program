import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;

public class Driver {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Usage: java Driver <input file>");
            return;
        }

        String filePath = args[0];
        String sourceCode = "";

        try {
            sourceCode = Files.readString(Paths.get(filePath));
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }

        // ----- LEXICAL ANALYSIS -----
        Lex lexer = new Lex(sourceCode);
        LexToken[] tokens = lexer.getTokens();

        System.out.println("TOKENS:");
        if (tokens != null) {
            for (LexToken t : tokens) {
                System.out.println(t);
            }
        }

        System.out.println("\nLEX ERRORS:");
        LexError[] lexErrors = lexer.getErrors();
        for (LexError e : lexErrors) {
            System.out.println(e.message);
        }

        // ----- SYNTAX ANALYSIS -----
        if (tokens != null) {
            Syntax syntax = new Syntax(tokens);
            SyntaxNode tree = syntax.parse();

            System.out.println("\nSYNTAX TREE:");
            Syntax.printSyntaxTree(tree, 0);

            System.out.println("\nSYNTAX ERRORS:");
            SyntaxError[] syntaxErrors = syntax.getErrors();
            for (SyntaxError e : syntaxErrors) {
                System.out.println(e.message);
            }

            // ----- SEMANTIC ANALYSIS -----
            Semantic semantic = new Semantic(tree);

            System.out.println("\nSEMANTIC ERRORS:");
            SemanticError[] semanticErrors = semantic.getErrors();
            for (SemanticError e : semanticErrors) {
                System.out.println(e.message);
            }
        }
    }
}
