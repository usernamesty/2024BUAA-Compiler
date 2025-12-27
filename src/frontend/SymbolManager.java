package frontend;

import java.util.HashMap;
import java.util.Stack;

public class SymbolManager {
    public static final SymbolManager manager = new SymbolManager();
    private Stack<SymbolTable> symbolTables;
    private HashMap<Integer,SymbolTable> tableHashMap = new HashMap<>();
    private int num = 1;
    private Symbol lastFunc;
    public int loopDepth;

    public SymbolManager() {
        symbolTables = new Stack<>();
        SymbolTable symbolTable = new SymbolTable(1,0);
        symbolTables.push(symbolTable);
        tableHashMap.put(num,symbolTable);
        loopDepth = 0;
    }

    public Stack<SymbolTable> getSymbolTables() {
        return symbolTables;
    }

    public boolean hasSameName(String name) {
        SymbolTable curTable = symbolTables.peek();
        for (Symbol symbol : curTable.symbols) {
            if (symbol.value.equals(name)) {
                return true;
            }
        }
        return false;
    }

    public Symbol hasDeclare(String name) {
        SymbolTable curTable = symbolTables.peek();
        int id = curTable.id;
        while (id != 0) {
            for (Symbol symbol : curTable.symbols){
                if (symbol.value.equals(name)){
                    return symbol;
                }
            }
            id = curTable.fatherId;
            curTable = tableHashMap.get(id);
        }
        return null;
    }

    public Symbol findDefinedVar(String name,SymbolTable curTable) {
        int id = curTable.id;
        while (id != 0) {
            for (Symbol symbol : curTable.symbols){
                if (symbol.value.equals(name) && symbol.isValid){
                    return symbol;
                }
            }
            id = curTable.fatherId;
            curTable = tableHashMap.get(id);
        }
        return null;
    }



    public int getNum() {
        return num;
    }

    public void addSymbolTable(SymbolTable symbolTable) {
        num++;
        symbolTables.peek().addTable(symbolTable);
        symbolTables.push(symbolTable);
        tableHashMap.put(num,symbolTable);
    }

    public void exitTable() {
        symbolTables.pop();
    }

    public SymbolTable getSymbolTable (int num1) {
        return tableHashMap.get(num1);
    }

    public HashMap<Integer, SymbolTable> getTableHashMap() {
        return tableHashMap;
    }
}
