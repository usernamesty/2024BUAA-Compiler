package frontend.AST.Val;

import frontend.AST.Exp.Exp;
import frontend.LexType;
import frontend.Symbol;
import frontend.SymbolTable;
import frontend.Token;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import static frontend.SymbolManager.manager;

public class LVal {
    private int type;
    //1
    private Token iDent;
    //2
    private Token lBracket;
    private Token rBracket;
    private Exp exp = null;
    public LVal(Token i) {
        type = 1;
        iDent = i;
    }

    public LVal(Token i,Token l,Exp e,Token r) {
        type = 2;
        iDent = i;
        lBracket = l;
        rBracket = r;
        exp = e;
    }

    public void postorder() {
        Path path = Paths.get("parser.txt");
        try {
            if (type == 1){
                Files.write(path, iDent.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
            } else if (type == 2) {
                Files.write(path, iDent.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
                Files.write(path, lBracket.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
                exp.postorder();
                if (rBracket != null) {
                    Files.write(path, rBracket.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
                }
            }
            Files.write(path, "<LVal>\n".getBytes(StandardCharsets.UTF_8),StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    //LVal → Ident ['[' Exp ']'] // k


    public Token getiDent() {
        return iDent;
    }

    public int getType() {
        return type;
    }

    public Exp getExp() {
        return exp;
    }

    public int getIntValue(SymbolTable curTable) {
        Symbol symbol = manager.findDefinedVar(iDent.getTokenValue(),curTable);
        if (type == 1) {
            return symbol.IntValue;
        }
        else {
            return symbol.IntArrayValue.get(exp.getIntValue(curTable));
        }
    }
}
