package frontend.AST.Exp;

import frontend.SymbolTable;
import frontend.Token;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class MulExp {
    private int type;
    private UnaryExp unaryExp;
    private MulExp mulExp = null;
    private Token opCode; //'*' | '/' | '%'
    public MulExp(UnaryExp exp) {
        type = 1;
        unaryExp = exp;
        mulExp = null;
        opCode = null;
    }
    public MulExp(UnaryExp unaryExp1,MulExp mulExp1,Token t) {
        type = 2;
        mulExp = mulExp1;
        unaryExp = unaryExp1;
        opCode = t;
    }

    public void postorder() {
        Path path = Paths.get("parser.txt");
        try {
            if (mulExp != null){
                mulExp.postorder();
                Files.write(path, opCode.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
            }
            unaryExp.postorder();
            Files.write(path, "<MulExp>\n".getBytes(StandardCharsets.UTF_8),StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public MulExp getMulExp() {
        return mulExp;
    }

    public int getType() {
        return type;
    }

    public UnaryExp getUnaryExp() {
        return unaryExp;
    }

    public int getIntValue(SymbolTable curTable) {
        if (type == 1) {
            return unaryExp.getIntValue(curTable);
        }
        else {
            if (opCode.getTokenValue().equals("*")) {
                return mulExp.getIntValue(curTable) * unaryExp.getIntValue(curTable);
            } else if (opCode.getTokenValue().equals("/")) {
                return mulExp.getIntValue(curTable) / unaryExp.getIntValue(curTable);
            } else {
                return mulExp.getIntValue(curTable) % unaryExp.getIntValue(curTable);
            }
        }
    }

    public Token getOpCode() {
        return opCode;
    }
}
