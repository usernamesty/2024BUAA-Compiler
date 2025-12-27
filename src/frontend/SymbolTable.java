package frontend;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class SymbolTable {
    public int id; 		// 当前符号表的id。
    public int fatherId; 	// 外层符号表的id。
    public ArrayList<Symbol> symbols = new ArrayList<>();
    public ArrayList<SymbolTable> sonOfTable = new ArrayList<>();

    public SymbolTable(int id,int fatherId) {
        this.id = id;
        this.fatherId = fatherId;
    }

    public void addSymbol(Symbol symbol) {
        symbols.add(symbol);
    }

    public void addTable(SymbolTable s) {
        sonOfTable.add(s);
    }

    public void printSymbol(){
        Path path = Paths.get("symbol.txt");
        for (Symbol symbol : symbols){
            try {
                Files.write(path, symbol.SymbolValue().getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        for (SymbolTable symbolTable : sonOfTable){
            symbolTable.printSymbol();
        }
    }

    public Symbol getDefinedVar(String s) {
        for (Symbol symbol : symbols) {
            if (symbol.value.equals(s)) {
                return symbol;
            }
        }
        return null;
    }
}
