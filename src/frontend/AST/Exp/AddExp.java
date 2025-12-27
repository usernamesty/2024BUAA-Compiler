package frontend.AST.Exp;

import frontend.SymbolTable;
import frontend.Token;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class AddExp {
    private int type ;
    private MulExp mulExp;
    private AddExp addExp;
    private Token addOrMinus;
    private int IntValue;
    private char CharValue;
    public AddExp(MulExp exp) {
        type = 1;
        mulExp = exp;
        addExp = null;
        addOrMinus = null;
    }
    public AddExp(MulExp mulExp1,AddExp addExp1,Token t) {
        type = 2;
        mulExp = mulExp1;
        addExp = addExp1;
        addOrMinus = t;
    }

    public void postorder() {
        Path path = Paths.get("parser.txt");
        try {
            if (addExp != null){
                addExp.postorder();
                Files.write(path, addOrMinus.toString().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
            }
            mulExp.postorder();
            Files.write(path, "<AddExp>\n".getBytes(StandardCharsets.UTF_8),StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    //AddExp → MulExp | AddExp ('+' | '−') MulExp

    public int getIntValue(SymbolTable curTable) {
        if (type == 1) {
            return mulExp.getIntValue(curTable);
        }
        else {
            if (addOrMinus.getTokenValue().equals("+")) {
                return addExp.getIntValue(curTable) + mulExp.getIntValue(curTable);
            }
            else {
                return addExp.getIntValue(curTable) - mulExp.getIntValue(curTable);
            }
        }
    }

    public AddExp getAddExp() {
        return addExp;
    }

    public int getType() {
        return type;
    }

    public MulExp getMulExp() {
        return mulExp;
    }

    public Token getAddOrMinus() {
        return addOrMinus;
    }
}
