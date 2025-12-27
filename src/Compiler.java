import LLVM.Builder.ModuleBuilder;
import LLVM.LLVMModule;
import error.ErrorType;
import frontend.*;
import frontend.AST.CompUnit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;

import static frontend.SymbolManager.manager;

public class Compiler {

    private static ArrayList<Token> tokens = new ArrayList<>();
    private static ArrayList<Token> errorTokens = new ArrayList<>();
    private static CompUnit compUnit;

    public static void main(String[] args) {
        lexical_Analysis();
        //lexical_Analysis_output();
        parse();
        analyze();
        if (errorTokens.isEmpty()) {
            LLVM1();
        } else {
            String errorFilePath = "error.txt";
            StringBuilder sb = new StringBuilder();
            for (Token t : errorTokens) {
                sb.append(t.getLineNum());
                sb.append(" ");
                sb.append(t.getErrorType().getError_type());
                sb.append("\n");
            }
            try {
                Files.write(Paths.get(errorFilePath), sb.toString().getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static void lexical_Analysis_output() {
        String lexerFilePath = "lexer.txt";
        String errorFilePath = "error.txt";
        if (errorTokens.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (Token t : tokens) {
                sb.append(t.getLexType().getTypeValue());
                sb.append(" ");
                sb.append(t.getTokenValue());
                sb.append("\n");
            }
            try {
                Files.write(Paths.get(lexerFilePath), sb.toString().getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        else {
            StringBuilder sb = new StringBuilder();
            for (Token t : errorTokens) {
                sb.append(t.getLineNum());
                sb.append(" ");
                sb.append(t.getErrorType().getError_type());
                sb.append("\n");
            }
            try {
                Files.write(Paths.get(errorFilePath), sb.toString().getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }


    private static void lexical_Analysis() {
        String sourceFilePath = "testfile.txt";
        String source;
        try {
            source = new String(Files.readAllBytes(Paths.get(sourceFilePath)));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Lexer lexer = new Lexer(source);
        while (lexer.hasNext()) {
            Token token = lexer.getToken();
            if (token.getErrorType() == null && token.getLexType() != null){
                tokens.add(token);
            } else if (token.getErrorType() != null && token.getLexType() == null) {
                errorTokens.add(token);
                if (token.getTokenValue() == "&") {
                    Token correctToken = new Token(LexType.AND, token.getLineNum(),"&&");
                    tokens.add(correctToken);
                }
                else {
                    Token correctToken = new Token(LexType.OR, token.getLineNum(),"||");
                    tokens.add(correctToken);
                }
            }
        }

    }

    private static void parse() {
        Parser parser = new Parser(tokens);
        compUnit = parser.parseCompUnit();
        errorTokens.addAll(parser.getErrors());
        errorTokens.sort(Comparator.comparingInt(Token::getLineNum));
//        if (errorTokens.isEmpty()) {
//            Path filePath = Paths.get("parser.txt");
//            try {
//                // 创建一个空文件
//                Files.createFile(filePath);
//            } catch (IOException e) {
//                // 如果文件已存在，输出提示信息
//            }
//            compUnit.postorder();
//        }
//        else {
//            String errorFilePath = "error.txt";
//            StringBuilder sb = new StringBuilder();
//            for (Token t : errorTokens) {
//                sb.append(t.getLineNum());
//                sb.append(" ");
//                sb.append(t.getErrorType().getError_type());
//                sb.append("\n");
//            }
//            try {
//                Files.write(Paths.get(errorFilePath), sb.toString().getBytes(StandardCharsets.UTF_8));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        }
    }

    private static void analyze() {
        Analyzer analyzer = new Analyzer(compUnit);
        analyzer.analyzeCompUnit();
        errorTokens.addAll(analyzer.getErrors());
        errorTokens.sort(Comparator.comparingInt(Token::getLineNum));
//        if (errorTokens.isEmpty()) {
//            Path filePath = Paths.get("symbol.txt");
//            try {
//                // 创建一个空文件
//                Files.createFile(filePath);
//            } catch (IOException e) {
//                // 如果文件已存在，输出提示信息
//            }
//            manager.getSymbolTables().peek().printSymbol();
//        }
//        else {
//            String errorFilePath = "error.txt";
//            StringBuilder sb = new StringBuilder();
//            for (Token t : errorTokens) {
//                sb.append(t.getLineNum());
//                sb.append(" ");
//                sb.append(t.getErrorType().getError_type());
//                sb.append("\n");
//            }
//            try {
//                Files.write(Paths.get(errorFilePath), sb.toString().getBytes(StandardCharsets.UTF_8));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        }
    }

    private static void LLVM1() {
        ModuleBuilder moduleBuilder = new ModuleBuilder(compUnit);
        LLVMModule module = moduleBuilder.getNewModule();
        if (errorTokens.isEmpty()) {
            Path filePath = Paths.get("llvm_ir.txt");
            try {
                // 创建一个空文件
                Files.createFile(filePath);
            } catch (IOException e) {
                // 如果文件已存在，输出提示信息
            }
            try {
                Files.write(filePath, module.LLVMPrintValue().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        else {
            String errorFilePath = "error.txt";
            StringBuilder sb = new StringBuilder();
            for (Token t : errorTokens) {
                sb.append(t.getLineNum());
                sb.append(" ");
                sb.append(t.getErrorType().getError_type());
                sb.append("\n");
            }
            try {
                Files.write(Paths.get(errorFilePath), sb.toString().getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

}
