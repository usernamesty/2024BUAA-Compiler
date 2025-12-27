package frontend;

import frontend.AST.Character;
import frontend.AST.FuncFParam;
import frontend.AST.FuncFParams;

import java.util.ArrayList;

public class Symbol {
    //
    // public int id;		// 当前单词对应的id。
    public int tableId; 	// 当前单词所在的符号表编号。
    public String value; 	// 当前单词所对应的字符串。
    public int type; 		// 0 -> var, 1 -> array, 2 -> func
    public String bType; 	// int/char/void
    public int con;		// 0 -> const, 1 -> var

    public int lineNum;
    // 数组的维数：a[dim1] dim1
    // 变量的值：val，寄存器：reg
    public int reg;
    // func：
    public int IntValue;
    public char CharValue;
    public ArrayList<Integer> IntArrayValue = new ArrayList<>();
    public String CharArrayValue;
    public int arraySize;
    public int paramNum;	// 参数数量
    public boolean isValid = false;
    public ArrayList<FuncFParam> paramTypeList = new ArrayList<>();	// 参数类型

    public Symbol(int id,String value,int type,String bType,int con,int num) {
        tableId = id;
        this.value = value;
        this.bType = bType;
        this.type = type;
        this.con = con;
        this.lineNum = num;
    }

    public void setParamTypeList(ArrayList<FuncFParam> paramTypeList) {
        this.paramTypeList = paramTypeList;
    }

    public String SymbolValue() {
        String symbolType = "";
        if (con == 0 && type != 2) {
            symbolType = symbolType + "Const";
        }
        if (bType.equals("int")) {
            symbolType = symbolType + "Int";
        } else if (bType.equals("char")) {
            symbolType = symbolType + "Char";
        } else if (bType.equals("void")) {
            symbolType = symbolType + "Void";
        }

        if (type == 1) {
            symbolType = symbolType + "Array";
        } else if (type == 2) {
            symbolType = symbolType + "Func";
        }
        return tableId + " " + value + " "+ symbolType + "\n";
    }
}
