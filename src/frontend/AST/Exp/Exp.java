package frontend.AST.Exp;

import frontend.SymbolTable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class Exp {
    private AddExp addExp;

    public Exp(AddExp addExp) {
        this.addExp = addExp;
    }

    public void postorder() {
        addExp.postorder();
        Path path = Paths.get("parser.txt");
        try {
            Files.write(path, "<Exp>\n".getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public AddExp getAddExp() {
        return addExp;
    }

    public int getIntValue(SymbolTable curTable) {
        return addExp.getIntValue(curTable);
    }
}
