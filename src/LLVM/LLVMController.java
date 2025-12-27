package LLVM;

import LLVM.Type.LLVMValueType;
import frontend.AST.CompUnit;
import frontend.AST.Decl.ConstDecl;
import frontend.AST.Decl.Decl;
import frontend.AST.Decl.VarDecl;
import frontend.AST.Def.ConstDef;
import frontend.AST.Def.VarDef;
import frontend.AST.Exp.ConstExp;
import frontend.AST.Exp.Exp;
import frontend.Symbol;

import java.util.ArrayList;

import static frontend.SymbolManager.manager;

public class LLVMController {
    public static LLVMController controller = new LLVMController();
    private ArrayList<GlobalVariable> putString = new ArrayList<>();

    public LLVMController() {

    }

    public void AddPutStrings(GlobalVariable variable) {
        putString.add(variable);
    }

    public ArrayList<GlobalVariable> setGlobalVariable(CompUnit compUnit) {
        ArrayList<GlobalVariable> variables = new ArrayList<>();
        ArrayList<Decl> decls = compUnit.getDeclList();
        for (Decl decl : decls) {
            if (decl.getType() == 1) {
                ConstDecl constDecl = decl.getConstDecl();
                String valType = constDecl.getBType().getTokenValue();
                ArrayList<ConstDef> defs = constDecl.getConstDefArrayList();
                for (ConstDef def : defs) {
                    if (def.getType() == 1 && valType.equals("int")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.INT,def.getiDent().getTokenValue()
                                , GlobalVariable.BType.Int);
                        int val = def.getConstInitVal().getSingleConstExp().getIntValue(manager.getSymbolTable(1));
                        temp.setIntValue(val);
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());
                        symbol.isValid = true;
                        symbol.arraySize = -1;
                        symbol.IntValue = val;
                        variables.add(temp);
                    } else if (def.getType() == 1 && valType.equals("char")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.CHAR,def.getiDent().getTokenValue()
                                ,GlobalVariable.BType.Char);
                        int val = 1;
                        if (def.getConstInitVal().getSingleConstExp().getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getType() == 4) {
                            String s = def.getConstInitVal().getSingleConstExp().getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getCharacter().getCharacter().getTokenValue();
                            if (s.length() == 4) {
                                val = deal4String(s);
                            }
                            else val = s.charAt(1);
                        }
                        else {
                            val = (char) def.getConstInitVal().getSingleConstExp().getIntValue(manager.getSymbolTable(1));
                        }
                        temp.setCharValue((char) val);
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = -1;
                        symbol.CharValue = (char) val;
                        variables.add(temp);
                    } else if (def.getType() == 2 && valType.equals("char")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.CHAR,def.getiDent().getTokenValue()
                                ,GlobalVariable.BType.CharArray);
                        if (def.getConstInitVal().getType() == 3) {
                            String s = def.getConstInitVal().getStringConst().getTokenValue();
                            temp.setCharArrayValue(s);
                            temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                            Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                            symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                            symbol.CharArrayValue = s;
                            variables.add(temp);
                        }
                        else {
                            ArrayList<ConstExp> exps = def.getConstInitVal().getConstExpArrayList();
                            StringBuilder sb = new StringBuilder();
                            sb.append("\"");
                            for (ConstExp exp : exps) {
                                String s1 = exp.getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getCharacter().getCharacter().getTokenValue();
                                if (s1.length() == 3)
                                    sb.append(s1.charAt(1));
                                else {
                                    int c = deal4String(s1);
                                    sb.append((char)c);
                                }
                            }
                            sb.append("\"");
                            temp.setCharArrayValue(sb.toString());
                            temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                            Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                            symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                            symbol.CharArrayValue = sb.toString();
                            variables.add(temp);
                        }

                    } else if (def.getType() == 2 && valType.equals("int")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.INT,def.getiDent().getTokenValue()
                                ,GlobalVariable.BType.IntArray);
                        ArrayList<Integer> s = def.getConstInitVal().getIntArray(manager.getSymbolTable(1));
                        temp.setIntArrayValue(s);
                        temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                        symbol.IntArrayValue = s;
                        variables.add(temp);
                    }
                }
            } else {
                VarDecl varDecl = decl.getVarDecl();
                String valType = varDecl.getBType().getTokenValue();
                ArrayList<VarDef> defs = varDecl.getVarDefArrayList();
                for (VarDef def : defs) {
                    if (def.getType() == 3 && valType.equals("int")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.INT,def.getiDent().getTokenValue()
                                , GlobalVariable.BType.Int);
                        int val = def.getInitVal().getExp().getIntValue(manager.getSymbolTable(1));
                        temp.setIntValue(val);
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = -1;
                        symbol.IntValue = val;
                        variables.add(temp);
                    } else if (def.getType() == 1 && valType.equals("int")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.INT,def.getiDent().getTokenValue()
                                , GlobalVariable.BType.Int);
                        int val = 0;
                        temp.setIntValue(val);
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = -1;
                        symbol.IntValue = val;
                        variables.add(temp);
                    }

                    else if (def.getType() == 3 && valType.equals("char")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.CHAR,def.getiDent().getTokenValue()
                                , GlobalVariable.BType.Char);
                        int val = 1;
                        if (def.getInitVal().getExp().getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getType() == 4) {
                            String s = def.getInitVal().getExp().getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getCharacter().getCharacter().getTokenValue();
                            if (s.length() == 4) {
                                val = deal4String(s);
                            }
                            else val = s.charAt(1);
                        }
                         else {
                             val = (char) def.getInitVal().getExp().getIntValue(manager.getSymbolTable(1));
                        }
                        temp.setCharValue((char) val);
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = -1;
                        symbol.CharValue = (char) val;
                        variables.add(temp);
                    }
                    else if (def.getType() == 1 && valType.equals("char")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.CHAR,def.getiDent().getTokenValue()
                                , GlobalVariable.BType.Char);
                        temp.setCharValue((char) 0);
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = -1;
                        symbol.CharValue = (char) 0;
                        variables.add(temp);
                    }
                    else if (def.getType() == 4 && valType.equals("char")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.CHAR,def.getiDent().getTokenValue()
                                , GlobalVariable.BType.CharArray);
                        if (def.getInitVal().getType() == 3) {
                            String s = def.getInitVal().getStringConst().getTokenValue();
                            temp.setCharArrayValue(s);
                            temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                            Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                            symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                            symbol.CharArrayValue = s;
                            variables.add(temp);
                        }
                         else {
                             ArrayList<Exp> exps = def.getInitVal().getExpressions();
                             StringBuilder sb = new StringBuilder();
                             sb.append("\"");
                             for (Exp exp : exps) {
                                 if (exp.getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getType() == 4) {
                                     String s1 = exp.getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getCharacter().getCharacter().getTokenValue();
                                     if (s1.length() == 3)
                                         sb.append(s1.charAt(1));
                                     else {
                                         int c = deal4String(s1);
                                         sb.append((char) c);
                                     }
                                 } else {
                                     int c = exp.getIntValue(manager.getSymbolTable(1));
                                     sb.append((char) c);
                                 }
                             }
                            sb.append("\"");
                            temp.setCharArrayValue(sb.toString());
                            temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                            Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                            symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                            symbol.CharArrayValue = sb.toString();
                            variables.add(temp);
                        }
                    } else if (def.getType() == 4 && valType.equals("int")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.INT,def.getiDent().getTokenValue()
                                , GlobalVariable.BType.IntArray);
                        ArrayList<Integer> s = def.getInitVal().getIntArray(manager.getSymbolTable(1));
                        temp.setIntArrayValue(s);
                        temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                        symbol.IntArrayValue = s;
                        variables.add(temp);
                    }
                    else if (def.getType() == 2 && valType.equals("char")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.CHAR,def.getiDent().getTokenValue()
                                ,GlobalVariable.BType.CharArray);
                        String s = "";
                        temp.setCharArrayValue(s);
                        temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                        symbol.CharArrayValue = s;
                        variables.add(temp);
                    } else if (def.getType() == 2 && valType.equals("int")) {
                        GlobalVariable temp = new GlobalVariable(LLVMValueType.INT,def.getiDent().getTokenValue()
                                ,GlobalVariable.BType.UnInitialed_IntArray);
                        ArrayList<Integer> s = new ArrayList<>();
                        for (int i = 0; i < def.getConstExp().getIntValue(manager.getSymbolTable(1)); i++) {
                            s.add(0);
                        }
                        temp.setIntArrayValue(s);
                        temp.setArraySize(def.getConstExp().getIntValue(manager.getSymbolTable(1)));
                        Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());symbol.isValid = true;
                        symbol.arraySize = def.getConstExp().getIntValue(manager.getSymbolTable(1));
                        symbol.IntArrayValue = s;
                        variables.add(temp);
                    }
                }
            }
        }
        return variables;
    }

    private int deal4String(String s) {
        int result;
        if (s.charAt(2)=='a'){
            result =7;
        } else if (s.charAt(2)=='b'){
            result = 8;
        } else if (s.charAt(2)=='t'){
            result = 9;
        } else if (s.charAt(2)=='n') {
            result = 10;
        } else if (s.charAt(2)=='v') {
            result = 11;
        } else if (s.charAt(2)=='f') {
            result = 12;
        } else if (s.charAt(2)=='"') {
            result = 34;
        } else if (s.charAt(2)=='\'') {
            result = 39;
        } else if (s.charAt(2)=='\\') {
            result = 92;
        } else if (s.charAt(2)=='0') {
            result = 0;
        } else {
            result = 0;
        }
        return result;
    }

    public ArrayList<GlobalVariable> getPutString() {
        return putString;
    }
}
