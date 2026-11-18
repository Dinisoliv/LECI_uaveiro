
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.stringtemplate.v4.ST;

import semantic.*;

public class SafeLangMain {

    public static void main(String[] args) {

        if (args.length < 1) {
            usage();
        }

        boolean compileMode = false;

        String inputFile;
        String outputFile = null;

        if (args[0].equals("--compile")) {

            if (args.length != 3) {

                System.err.println(
                    "Usage: SafeLangMain --compile <input.sl> <output.py>"
                );

                System.exit(1);
            }

            compileMode = true;

            inputFile = args[1];
            outputFile = args[2];

        } else {

            if (args.length != 1) {

                System.err.println(
                    "Usage: SafeLangMain <program.sl>"
                );

                System.exit(1);
            }

            inputFile = args[0];
        }

        try {

            CharStream input =
                CharStreams.fromFileName(inputFile);

            SafeLangLexer lexer =
                new SafeLangLexer(input);

            final int[] lexerErrors = {0};

            lexer.removeErrorListeners();

            lexer.addErrorListener(
                new BaseErrorListener() {

                    @Override
                    public void syntaxError(
                        Recognizer<?, ?> recognizer,
                        Object offendingSymbol,
                        int line,
                        int charPositionInLine,
                        String msg,
                        RecognitionException e
                    ) {

                        lexerErrors[0]++;

                        System.err.println(
                            "line " +
                            line +
                            ":" +
                            charPositionInLine +
                            " " +
                            msg
                        );
                    }
                }
            );

            CommonTokenStream tokens =
                new CommonTokenStream(lexer);

            SafeLangParser parser =
                new SafeLangParser(tokens);

            ParseTree tree =
                parser.program();

            if (
                lexerErrors[0] > 0 ||
                parser.getNumberOfSyntaxErrors() > 0
            ) {

                System.err.println(
                    "Syntax errors detected."
                );

                System.exit(1);
            }

            SemanticVisitor semantic =
                new SemanticVisitor();

            semantic.visit(tree);

            if (!semantic.getErrors().isEmpty()) {

                for (SemanticError err : semantic.getErrors()) {
                    System.err.println(err);
                }

                System.exit(1);
            }

            if (compileMode) {

                CodeGenVisitor codeGen =
                    new CodeGenVisitor();

                ST result =
                    codeGen.visit(tree);

                Files.write(
                    Paths.get(outputFile),
                    result.render().getBytes()
                );

                System.out.println(
                    "Generated: " + outputFile
                );

            } else {

                Interpreter interpreter =
                    new Interpreter();

                interpreter.visit(tree);
            }

        } catch (IOException e) {

            System.err.println(
                "I/O error: " + e.getMessage()
            );

            System.exit(1);

        } catch (RecognitionException e) {

            System.err.println(
                "Recognition error: " + e.getMessage()
            );

            System.exit(1);

        } catch (Exception e) {

            e.printStackTrace();

            System.exit(1);
        }
    }

    private static void usage() {

        System.err.println();
        System.err.println("Usage:");
        System.err.println();
        System.err.println("Interpret:");
        System.err.println(
            "  SafeLangMain <program.sl>"
        );
        System.err.println();
        System.err.println("Compile:");
        System.err.println(
            "  SafeLangMain --compile <program.sl> <output.py>"
        );

        System.exit(1);
    }
}
