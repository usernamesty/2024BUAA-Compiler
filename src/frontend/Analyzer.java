package frontend;

import error.ErrorType;
import frontend.AST.*;
import frontend.AST.Decl.ConstDecl;
import frontend.AST.Decl.Decl;
import frontend.AST.Decl.VarDecl;
import frontend.AST.Def.ConstDef;
import frontend.AST.Def.FuncDef;
import frontend.AST.Def.MainFuncDef;
import frontend.AST.Def.VarDef;
import frontend.AST.Exp.*;
import frontend.AST.Val.InitVal;
import frontend.AST.Val.LVal;

import java.util.ArrayList;

import static frontend.SymbolManager.manager;

public class
Analyzer {
    private ArrayList<Token> errors = new ArrayList<>();
    private CompUnit compUnit;

    public Analyzer(CompUnit compUnit){
        this.compUnit = compUnit;
    }

    public ArrayList<Token> getErrors() {
        return errors;
    }

    public void analyzeCompUnit() {
        ArrayList<Decl> declarations = compUnit.getDeclList();
        for (Decl decl : declarations){
            analyzeDecl(decl);
        }
        ArrayList<FuncDef> funcDefinitions = compUnit.getFuncDefs();
        for (FuncDef funcDef: funcDefinitions){
            analyzeFuncDef(funcDef);
        }
        analyzeMainFuncDef(compUnit.getMainFuncDef());
    }

    public void analyzeDecl(Decl decl) {
        if (decl.getType() == 1) {
            analyzeConstDecl(decl.getConstDecl());
        }
        else {
            analyzeVarDecl(decl.getVarDecl());
        }
    }

    private void analyzeConstDecl(ConstDecl constDecl) {
        String bType = constDecl.getBType().getTokenValue();
        ArrayList<ConstDef> definitions = constDecl.getConstDefArrayList();
        for (ConstDef constDef : definitions) {
            int type;
            if (constDef.getlBracken() != null) {
                type = 1;
            }
            else {
                type = 0;
            }
            String name = constDef.getiDent().getTokenValue();
            Symbol newSymbol = new Symbol(manager.getSymbolTables().peek().id, name, type,bType,0,constDef.getiDent().getLineNum());
            if (!manager.hasSameName(name)) {
                manager.getSymbolTables().peek().addSymbol(newSymbol);
            } else {
                Token error = new Token(ErrorType.NAME_REDEFINE_VAR,constDef.getiDent().getLineNum(),"");
                errors.add(error);
            }
        }
    }

    private void analyzeVarDecl(VarDecl varDecl) {
        String bType = varDecl.getBType().getTokenValue();
        ArrayList<VarDef> definitions = varDecl.getVarDefArrayList();
        for (VarDef varDef : definitions) {
            int type;
            if (varDef.getlBracken() != null) {
                type = 1;
            }
            else {
                type = 0;
            }
            String name = varDef.getiDent().getTokenValue();
            Symbol newSymbol = new Symbol(manager.getSymbolTables().peek().id, name, type,bType,1,varDef.getiDent().getLineNum());
            if (!manager.hasSameName(name)) {
                manager.getSymbolTables().peek().addSymbol(newSymbol);
            } else {
                Token error = new Token(ErrorType.NAME_REDEFINE_VAR,varDef.getiDent().getLineNum(),"");
                errors.add(error);
            }
            if (varDef.getEqual_sign() != null) {
                analyzeInitVal(varDef.getInitVal());
            }
        }
    }

    private void analyzeInitVal(InitVal initVal) {
        if (initVal.getType() == 1) {
            analyzeExp(initVal.getExp());
        } else if (initVal.getType() == 2) {
            ArrayList<Exp> expArrayList = initVal.getExpressions();
            for (Exp e : expArrayList) {
                analyzeExp(e);
            }
        }
    }

    private void analyzeFuncDef(FuncDef funcDef) {
        int cur_scope = manager.getSymbolTables().peek().id;
        SymbolTable curTable = manager.getSymbolTables().peek();
        String bType = funcDef.getFuncType().getFuncType().getTokenValue();
        String funcName = funcDef.getFuncName();
        Symbol symbol = new Symbol(cur_scope,funcName,2,bType,1, funcDef.getFuncLineNum());
        if (manager.hasSameName(funcName)) {
            Token error = new Token(ErrorType.NAME_REDEFINE_VAR,funcDef.getFuncLineNum(),"");
            errors.add(error);
        }
        else {
            if (funcDef.getFuncFParams() != null) {
                symbol.setParamTypeList(funcDef.getFuncFParams().getfParams());
            }
            curTable.addSymbol(symbol);
        }
//        SymbolTable newTable = new SymbolTable(cur_scope + 1,curTable.id);
//        manager.addSymbolTable(newTable);
        ArrayList<Symbol> symbols = new ArrayList<>();
        if (funcDef.getFuncFParams() != null) {
            ArrayList<FuncFParam> fParams = funcDef.getFuncFParams().getfParams();
            for (FuncFParam f : fParams) {
                int type = f.getType() == 1 ? 1 : 0;
                String iDentVal = f.getIDent().getTokenValue();
                String bType1 = f.getBType().getTokenValue();
                Symbol newSymbol = new Symbol(manager.getNum() + 1, iDentVal,type,bType1,1,f.getIDent().getLineNum());
                if (type == 1) {
                    newSymbol.arraySize = -1;
                }
                symbols.add(newSymbol);
            }
        }
        if (bType.equals("void")){
            checkFuncReturn(0,funcDef.getBlock(),funcDef.getBlock().getrBrace());
        } else {
            checkFuncReturn(1,funcDef.getBlock(),funcDef.getBlock().getrBrace());
        }
        analyzeBlock(symbols,funcDef.getBlock());
    }

    private void checkFuncReturn(int i, Block block, Token token) {
        ArrayList<BlockItem> blockItems=block.getBlockItems();
        if (blockItems == null){
            return;
        }

        if (i == 0) {
            for (BlockItem blockItem : blockItems) {
                if (blockItem.getType() == 2) {
                    Stmt stmt = blockItem.getStmt();
                    if (stmt.getType() == 7 && stmt.getReturn_exp() != null) {
                        Token error = new Token(ErrorType.EXTRA_RETURN, stmt.getReturn_sign().getLineNum(), "");
                        errors.add(error);
                    }
                    else if (stmt.getType() == 3) {
                        checkFuncReturn(i,stmt.getBlock(),token);
                    }
                    else if (stmt.getType() == 4) {
                        Stmt if_stmt = stmt.getIf_stmt();
                        Stmt else_stmt = stmt.getElse_stmt();

                        if (if_stmt.getType() == 7 && if_stmt.getReturn_exp() != null){
                            Token error = new Token(ErrorType.EXTRA_RETURN, if_stmt.getReturn_sign().getLineNum(), "");
                            errors.add(error);
                        } else if (if_stmt.getType() == 3){
                            checkFuncReturn(i,if_stmt.getBlock(),token);
                        }
                       if (else_stmt != null) {
                           if (else_stmt.getType() == 7 && else_stmt.getReturn_exp() != null){
                               Token error = new Token(ErrorType.EXTRA_RETURN, else_stmt.getReturn_sign().getLineNum(), "");
                               errors.add(error);
                           } else if (if_stmt.getType() == 3){
                               checkFuncReturn(i,else_stmt.getBlock(),token);
                           }
                       }

                    }
                    else if (blockItem.getType() == 5) {
                        Stmt for_stmt = stmt.getFor_stmt();
                        if (for_stmt.getType() == 7 && for_stmt.getReturn_exp() != null){
                            Token error = new Token(ErrorType.EXTRA_RETURN, for_stmt.getReturn_sign().getLineNum(), "");
                            errors.add(error);
                        } else if (for_stmt.getType() == 3){
                            checkFuncReturn(i,for_stmt.getBlock(),token);
                        }
                    }
                }
            }
        }

        if (i == 1) {
            if (blockItems.isEmpty()){
                Token error = new Token(ErrorType.LACK_OF_RETURN,token.getLineNum(),"");
                errors.add(error);
                return;
            }
            BlockItem blockItem = blockItems.get(blockItems.size() - 1);
            if (!(blockItem.getType() == 2 && blockItem.getStmt().getType() == 7)){
                Token error = new Token(ErrorType.LACK_OF_RETURN,token.getLineNum(),"");
                errors.add(error);
            }
        }
    }


    public void analyzeMainFuncDef(MainFuncDef mainFuncDef) {
        //checkReturn
        checkFuncReturn(1,mainFuncDef.getBlock(),mainFuncDef.getBlock().getrBrace());
        analyzeBlock(null,mainFuncDef.getBlock());
    }



    private void analyzeBlock(ArrayList<Symbol> symbols, Block block) {
        int cur_scope = manager.getNum();
        SymbolTable curTable = manager.getSymbolTables().peek();
        SymbolTable newTable = new SymbolTable(cur_scope + 1,curTable.id);
        manager.addSymbolTable(newTable);
        curTable = manager.getSymbolTables().peek();
        if (symbols != null) {
            for (Symbol symbol : symbols) {
                if (manager.hasSameName(symbol.value)) {
                    Token error = new Token(ErrorType.NAME_REDEFINE_VAR, symbol.lineNum, "");
                    errors.add(error);
                } else {
                    curTable.addSymbol(symbol);
                }
            }
        }

        for (BlockItem blockItem: block.getBlockItems()) {
            if (blockItem.getType() == 1) {
                analyzeDecl(blockItem.getDecl());
            }
            else {
                analyzeStmt(blockItem.getStmt());
            }
        }
        manager.exitTable();
    }

    private void analyzeStmt(Stmt stmt) {
        int type = stmt.getType();
        switch (type) {
            case 1: {
                Token iDent = stmt.getlVal().getiDent();
                Symbol temp = manager.hasDeclare(iDent.getTokenValue());
                if (temp != null && temp.con == 0) {
                    Token error = new Token(ErrorType.CONST_CHANGE, iDent.getLineNum(), "");
                    errors.add(error);
                }
                analyzeLval(stmt.getlVal());
                analyzeExp(stmt.getExp());
                break;
            }
            case 2: {
                if (stmt.getExp() != null) {
                    analyzeExp(stmt.getExp());
                }
                break;
            }
            case 3: {
                analyzeBlock(null,stmt.getBlock());
                break;
            }
            case 4: {
                analyzeCond(stmt.getIf_cond());
                analyzeStmt(stmt.getIf_stmt());
                if (stmt.getElse_sign() != null) {
                    analyzeStmt(stmt.getElse_stmt());
                }
                break;
            }
            case 5: {
                if (stmt.getF1() != null) { analyzeForStmt(stmt.getF1()); }
                if (stmt.getFor_cond() != null) { analyzeCond(stmt.getFor_cond()); }
                if (stmt.getF2() != null) { analyzeForStmt(stmt.getF2()); }
                manager.loopDepth++;
                analyzeStmt(stmt.getFor_stmt());
                manager.loopDepth--;
                break;
            }
            case 6: {
                if (manager.loopDepth == 0) {
                    Token error = new Token(ErrorType.EXTRA_BREAK_OR_CONTINUE, stmt.getBreak_continue_sign().getLineNum(), "");
                    errors.add(error);
                }
                break;
            }
            case 7: {
                if (stmt.getReturn_exp() != null) { analyzeExp(stmt.getReturn_exp()); }
                break;
            }
            case 8: {
                int printVarNum = stmt.getPrintf_exp().size();
                String printString = stmt.getStringConst().getTokenValue();
                int varInString = varInString(printString);
                if (printVarNum != varInString) {
                    Token error = new Token(ErrorType.MISMATCH_NUM_OF_VAR_IN_PRINTF,stmt.getStringConst().getLineNum(),"");
                    errors.add(error);
                }
                for (Exp exp : stmt.getPrintf_exp()) {
                    analyzeExp(exp);
                }

                break;
            }
            case 9: {
                Token iDent = stmt.getGet_LVal().getiDent();
                Symbol temp = manager.hasDeclare(iDent.getTokenValue());
                if (temp != null && temp.con == 0) {
                    Token error = new Token(ErrorType.CONST_CHANGE, iDent.getLineNum(), "");
                    errors.add(error);
                }
                analyzeLval(stmt.getGet_LVal());
                break;
            }
            default:
        }
    }

    private int varInString(String printString) {
        int num = 0;
        int pos = 0;
        while (pos < printString.length()) {
            if (printString.charAt(pos) == '%') {
                if (printString.charAt(pos + 1) == 'd' || printString.charAt(pos + 1) == 'c') {
                    num++;
                    pos += 2;
                } else { pos++; }
            }
            else { pos++; }
        }
        return num;
    }

    private void analyzeForStmt(ForStmt f1) {
        if (f1 == null) {
            return;
        }

        Token iDent = f1.getlVal().getiDent();
        Symbol temp = manager.hasDeclare(iDent.getTokenValue());
        if (temp != null && temp.con == 0) {
            Token error = new Token(ErrorType.CONST_CHANGE, iDent.getLineNum(), "");
            errors.add(error);
        }

        analyzeLval(f1.getlVal());
        analyzeExp(f1.getExp());
    }

    private void analyzeCond(Cond ifCond) {
        if (ifCond != null){
            analyzeLOrExp(ifCond.getlOrExp());
        }
    }

    private void analyzeLOrExp(LOrExp lOrExp) {
        if (lOrExp.getType() == 2) {
            analyzeLOrExp(lOrExp.getlOrExp());
        }
        analyzeLAndExp(lOrExp.getlAndExp());
    }

    private void analyzeLAndExp(LAndExp lAndExp) {
        if (lAndExp.getType() == 2) {
            analyzeLAndExp(lAndExp.getlAndExp());
        }
        analyzeEqExp(lAndExp.getEqExp());
    }

    private void analyzeEqExp(EqExp eqExp) {
        if (eqExp.getType() == 2) {
            analyzeEqExp(eqExp.getEqExp());
        }
        analyzeRelExp(eqExp.getRelExp());
    }

    private void analyzeRelExp(RelExp relExp) {
        if (relExp.getType() == 2) {
            analyzeRelExp(relExp.getRelExp());
        }
        analyzeAddExp(relExp.getAddExp());
    }

    private void analyzeExp(Exp exp) {
        analyzeAddExp(exp.getAddExp());
    }

    private void analyzeAddExp(AddExp addExp) {
        if (addExp.getType() == 2) {
            analyzeAddExp(addExp.getAddExp());
        }
        analyzeMulExp(addExp.getMulExp());
    }

    private void analyzeMulExp(MulExp mulExp) {
        if (mulExp.getType() == 2) {
            analyzeMulExp(mulExp.getMulExp());
        }
        analyzeUnaryExp(mulExp.getUnaryExp());
    }

    private void analyzeUnaryExp(UnaryExp unaryExp) {
        int type = unaryExp.getType();
        switch (type){
            case 1:
                analyzePrimaryExp(unaryExp.getPrimaryExp());
                break;
            case 2:
                Symbol symbol = manager.hasDeclare(unaryExp.getiDent().getTokenValue());
                if (symbol == null || symbol.type != 2) {
                    Token error = new Token(ErrorType.UNDEFINED_NAME_VAR, unaryExp.getiDent().getLineNum(), "");
                    errors.add(error);
                }
                else {
                    int rSize = unaryExp.getfParams() == null ? 0 : unaryExp.getfParams().getExpArrayList().size();
                    if (rSize != symbol.paramTypeList.size()) {
                        Token error = new Token(ErrorType.MISMATCH_NUM_PARAMETER, unaryExp.getiDent().getLineNum(), "");
                        errors.add(error);
                    }
                    else if (rSize != 0) {
                        ArrayList<FuncFParam> fParams = symbol.paramTypeList;
                        ArrayList<Exp> expArrayList = unaryExp.getfParams().getExpArrayList();
                        for (int i = 0;i < fParams.size(); i++) {
                            if (!checkType(fParams.get(i),expArrayList.get(i))) {
                                Token error = new Token(ErrorType.MISMATCH_TYPE_PARAMETER, unaryExp.getiDent().getLineNum(), "");
                                errors.add(error);
                                break;
                            }
                        }
                    }
                    analyzeFuncRParams(unaryExp.getfParams());
                }
                break;
            case 3:
                analyzeUnaryExp(unaryExp.getUnaryExp());
                break;
            default:

        }
    }

    private void analyzeFuncRParams(FuncRParams funcRParams) {
        if (funcRParams != null) {
            for (Exp exp : funcRParams.getExpArrayList()) {
                analyzeExp(exp);
            }
        }
    }

    private boolean checkType(FuncFParam funcFParam, Exp exp) {
        int varType1,varType2 = 0;//0->var,1->intArray,2->charArray
        if (funcFParam.getType() == 2 ) {
            varType1 = 0;
        } else if (funcFParam.getBType().getLexType() == LexType.CHARTK) {
            varType1 = 2;
        } else {
            varType1 = 1;
        }

        AddExp addExp = exp.getAddExp();
        MulExp mulExp = addExp.getMulExp();
        UnaryExp unaryExp = mulExp.getUnaryExp();
        if (addExp.getType() == 2) {
            varType2 = 0;
        } else if (mulExp.getType() == 2) {
            varType2 = 0;
        } else if (unaryExp.getType() != 1) {
            varType2 = 0;
        } else if (unaryExp.getPrimaryExp().getType() == 1) {
            varType2 = 0;
        } else if (unaryExp.getPrimaryExp().getType() == 2) {
            LVal lVal = unaryExp.getPrimaryExp().getlVal();
            if (lVal.getType() == 2) {
                varType2 = 0;
            } else  {
                Symbol symbol = manager.hasDeclare(lVal.getiDent().getTokenValue());
                if (symbol.type == 0) {
                    varType2 = 0;
                } else if (symbol.type == 1){
                    if (symbol.bType.equals("int")) {
                        varType2 = 1;
                    } else {
                      varType2 = 2;
                    }
                }
            }
        }

        return varType1 == varType2;
    }

    private void analyzePrimaryExp(PrimaryExp primaryExp) {
        if (primaryExp.getType() == 1){
            analyzeExp(primaryExp.getExp());
        } else if (primaryExp.getType() == 2) {
            analyzeLval(primaryExp.getlVal());
        }
    }

    private void analyzeLval(LVal lVal) {
        Token iDent = lVal.getiDent();
        if (manager.hasDeclare(iDent.getTokenValue()) == null) {
            Token error = new Token(ErrorType.UNDEFINED_NAME_VAR, iDent.getLineNum(), "");
            errors.add(error);
        }
        if (lVal.getType() == 2) {
            analyzeExp(lVal.getExp());
        }
    }

}
