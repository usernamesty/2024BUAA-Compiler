package LLVM.Builder;

import LLVM.Func.FuncRegCnt;
import LLVM.GlobalVariable;
import LLVM.Instruction.*;
import LLVM.LLVMBasicBlock;
import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;
import LLVM.Type.VarDimType;
import frontend.AST.BlockItem;
import frontend.AST.Decl.ConstDecl;
import frontend.AST.Decl.VarDecl;
import frontend.AST.Def.ConstDef;
import frontend.AST.Def.VarDef;
import frontend.AST.Exp.*;
import frontend.AST.FuncFParam;
import frontend.AST.FuncRParams;
import frontend.AST.Stmt;
import frontend.AST.Val.ConstInitVal;
import frontend.AST.Val.InitVal;
import frontend.AST.Val.LVal;
import frontend.Symbol;
import frontend.SymbolTable;

import javax.print.attribute.standard.PresentationDirection;
import java.util.ArrayList;
import java.util.Collection;

import static LLVM.LLVMController.controller;
import static frontend.SymbolManager.manager;

public class InstrBuilder {
    private SymbolTable symbolTable; // 当前符号表
    private LLVMBasicBlock basicBlock; // 父BasicBlock
    private BlockItem blockItem; // 传入的BlockItemEle
    private ArrayList<LLVMInstr> instructions;
    private FuncRegCnt functionCnt; // 函数变量名计数器
    private String funcType;
    private int curLabel;
    private int nextLabel;


    public InstrBuilder(String funcType,LLVMBasicBlock basicBlock, BlockItem blockItem, SymbolTable symbolTable,FuncRegCnt functionCnt) {
        this.symbolTable = symbolTable;
        this.basicBlock = basicBlock;
        this.blockItem = blockItem;
        instructions = new ArrayList<>();
        this.functionCnt = functionCnt;
        this.funcType = funcType;
    }

    public ArrayList<LLVMInstr> genLLVMInstr() {
        /*
         * 处理SysY中的ConstDecl语句
         * 在中间代码中，对于常值常数，不需要将其翻译为指令
         * 只用在符号表中保存齐SysY的变量名即可，在后续调用中以立即数形式存在
         */

        if (blockItem.getType() == 1 && blockItem.getDecl().getType() == 1) {
            ConstDecl constDecl = blockItem.getDecl().getConstDecl();
//            for (ConstDef def : constDecl.getConstDefArrayList()) {
//                String valType = constDecl.getBType().getTokenValue();
//                if (def.getType() == 1 && valType.equals("int")) {
//                    int val = def.getConstInitVal().getSingleConstExp().getIntValue();
//                    Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());
//                    symbol.IntValue = val;
//                } else if (def.getType() == 1 && valType.equals("char")) {
//                    int val = def.getConstInitVal().getSingleConstExp().getIntValue();
//                    Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());
//                    symbol.CharValue = (char) val;
//                } else if (def.getType() == 2 && valType.equals("char")) {
//                    String s = def.getConstInitVal().getStringConst().getTokenValue();
//                    Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());
//                    symbol.CharArrayValue = s;
//                } else if (def.getType() == 2 && valType.equals("int")) {
//                    ArrayList<Integer> s = def.getConstInitVal().getIntArray();
//                    Symbol symbol = manager.hasDeclare(def.getiDent().getTokenValue());
//                    symbol.IntArrayValue = s;
//                }
//            }
            genInstrFromConstVarDecl(blockItem.getDecl().getConstDecl());
        } else if (blockItem.getType() == 1 && blockItem.getDecl().getType() == 2) {
            genInstrFromVarDecl(blockItem.getDecl().getVarDecl());
        } else {
            Stmt stmt = blockItem.getStmt();
            switch (stmt.getType()) {
                case 1:
                    LVal lVal = stmt.getlVal();
                    ArrayList<LLVMInstr> instructions1 = new ArrayList<>();
                    Symbol stn = manager.findDefinedVar(lVal.getiDent().getTokenValue(), symbolTable);
                    LLVMValueType ty = stn.bType.equals("int") ? LLVMValueType.INT : LLVMValueType.CHAR;
                    RegType op2 = genInstrFromExp(stmt.getExp());
                    op2 = UniformTy1(op2, ty, instructions1);
                    if (lVal.getType() == 1) {
                        if (stn.tableId == 1) {
                            StoreInstr storeInstr = new StoreInstr(ty, op2, ty, lVal.getiDent().getTokenValue());
                            instructions1.add(storeInstr);
                        } else {
                            StoreInstr storeInstr = new StoreInstr(ty, op2, ty, stn.reg);
                            instructions1.add(storeInstr);
                        }
                    } else {
                        RegType op1 = genInstrFromLval_addr(lVal);
                        StoreInstr storeInstr = new StoreInstr(ty, op2, ty, op1.number);
                        instructions1.add(storeInstr);
                    }
                    this.instructions.addAll(instructions1);
                    break;
                case 2:
                    if (stmt.getExp() != null) {
                        genInstrFromExp(stmt.getExp());
                    }
                    break;
                case 3:
                    //cannot reach
                    break;
                case 4:
                    //IF

                    //cannot reach
                    break;
                case 5:
                    //FOR

                    //cannot reach
                    break;
                case 6://BREAK_CONTINUE
                    if (stmt.getBreak_continue_sign().getTokenValue().equals("break")){
                        BrInstr brInstr = new BrInstr(new RegType(nextLabel, RegType.Type.REGISTER,LLVMValueType.LABEL));
                        instructions.add(brInstr);
                    } else {
                        BrInstr brInstr = new BrInstr(new RegType(curLabel, RegType.Type.REGISTER,LLVMValueType.LABEL));
                        instructions.add(brInstr);
                    }
                    break;
                case 7: //return
                    if (stmt.getReturn_exp() != null) {
                        RegType regType = genInstrFromExp(stmt.getReturn_exp());
                        LLVMValueType funcReturnType;
                        if (funcType.equals("int")) {
                            funcReturnType = LLVMValueType.INT;
                        } else {
                            funcReturnType = LLVMValueType.CHAR;
                        }//对齐
                        regType = UniformTy1(regType, funcReturnType, instructions);
                        ReturnInstr returnInstr = new ReturnInstr(funcReturnType, regType);
                        instructions.add(returnInstr);
                    } else {
                        ReturnInstr returnInstr = new ReturnInstr(LLVMValueType.VOID, new RegType(0, RegType.Type.CONST, LLVMValueType.INT));
                        instructions.add(returnInstr);
                    }
                    break;
                case 8: //printf
                    String printString = stmt.getStringConst().getTokenValue();
                    ArrayList<Exp> exps = stmt.getPrintf_exp();
                    ArrayList<String> strings = new ArrayList<>();
                    ArrayList<LLVMValueType> types = new ArrayList<>();
                    ArrayList<Integer> signs = new ArrayList<>();
                    AnalyzePrintString(printString,types,strings,signs);
                    for (String s : strings){
                        String strName = ".str" + BlockCnt.defStrNum;
                        BlockCnt.defStrNum++;
                        GlobalVariable globalVariable = new GlobalVariable(strName,true,LLVMValueType.CHAR,s,s.length() - 1);
                        //modle.globalValueList.add(globalVariable);
                        controller.AddPutStrings(globalVariable);
                    }
                    int countExp = 0;
                    int i = 0;
                    for (Integer sign : signs) {
                        if (sign == 0) {
                            ArrayList<LLVMValueType> arg_types = new ArrayList<>();
                            ArrayList<RegType> regTypes = new ArrayList<>();
                            arg_types.add(LLVMValueType.INT);
                            RegType op = genInstrFromExp(exps.get(countExp));
                            //对齐
                            op = UniformTy1(op,LLVMValueType.INT,instructions);
                            regTypes.add(op);
                            if (types.get(countExp) == LLVMValueType.CHAR) {
                                CallInstr callInstr = new CallInstr(true, 0, "putch", LLVMValueType.VOID, arg_types, regTypes);
                                instructions.add(callInstr);
                            } else {
                                CallInstr callInstr = new CallInstr(true, 0, "putint", LLVMValueType.VOID, arg_types, regTypes);
                                instructions.add(callInstr);
                            }
                            countExp++;
                        } else {
                            String strName = ".str" + BlockCnt.printStrNum;
                            ArrayList<LLVMValueType> arg_types = new ArrayList<>();
                            ArrayList<RegType> regTypes = new ArrayList<>();
                            //准备地址
                            VarDimType varDimType = new VarDimType(LLVMValueType.CHAR,calcStringLen(strings.get(i)));
                            i++;
                            regTypes.add(getPointer2(strName,new RegType(0, RegType.Type.CONST,LLVMValueType.INT),varDimType));
                            arg_types.add(LLVMValueType.CHAR_ARRAY);
                            //调用函数
                            CallInstr callInstr = new CallInstr(true, 0, "putstr", LLVMValueType.VOID, arg_types, regTypes);
                            instructions.add(callInstr);
                            BlockCnt.printStrNum++;
                        }
                    }
                    break;
                case 9: //getInt/char()
                    LVal lVal1 = stmt.getGet_LVal();
                    Symbol symbol = manager.findDefinedVar(lVal1.getiDent().getTokenValue(), symbolTable); //stn
                    RegType result;
                    CallInstr callInstr;
                    TruncInstr truncInstr;
                    //获得函数返回值，int为I32,char为I8
                    if (stmt.getGetInt_sign() != null) {
                        int cnt = functionCnt.getCnt();
                        callInstr = new CallInstr(false, cnt, "getint", LLVMValueType.INT, new ArrayList<>(), new ArrayList<>());
                        result = new RegType(cnt, RegType.Type.REGISTER, LLVMValueType.INT);
                        instructions.add(callInstr);
                    } else {
                        int cnt = functionCnt.getCnt();
                        callInstr = new CallInstr(false, cnt, "getchar", LLVMValueType.INT, new ArrayList<>(), new ArrayList<>());
                        RegType re = new RegType(cnt, RegType.Type.REGISTER, LLVMValueType.INT);
                        cnt = functionCnt.getCnt();
                        truncInstr = new TruncInstr(cnt, LLVMValueType.INT, re, LLVMValueType.CHAR);
                        result = new RegType(cnt, RegType.Type.REGISTER, LLVMValueType.CHAR);
                        instructions.add(callInstr);
                        instructions.add(truncInstr);
                    }
                    //存储函数返回值
                    LLVMValueType ty1 = symbol.bType.equals("int") ? LLVMValueType.INT : LLVMValueType.CHAR;
                    if (symbol.tableId == 1 && lVal1.getType() == 1) {
                        StoreInstr storeInstr = new StoreInstr(ty1, result, ty1, lVal1.getiDent().getTokenValue());
                        instructions.add(storeInstr);
                    } else if (lVal1.getType() == 1) {
                        int ptr = symbol.reg;
                        StoreInstr storeInstr = new StoreInstr(ty1, result, ty1, ptr);
                        instructions.add(storeInstr);
                    } else if (lVal1.getType() == 2) {
                        RegType op = genInstrFromLval_addr(lVal1);
                        StoreInstr storeInstr = new StoreInstr(ty1, result, ty1, op.number);
                        instructions.add(storeInstr);
                    }
                    //添加指令到当前块
                    break;
                default:

            }
        }

        return this.instructions;
    }

    private void genInstrFromConstVarDecl(ConstDecl constDecl) {
        int sign;
        if (constDecl.getBType().getTokenValue().equals("int")){
            sign = 0;
        } else {
            sign = 1;
        }
        for (ConstDef cdf:constDecl.getConstDefArrayList()){
            genInstrFromConstDef(cdf,sign);
        }
    }

    private void genInstrFromConstDef(ConstDef constDef, int sign) {
        symbolTable.getDefinedVar(constDef.getiDent().getTokenValue()).isValid = true;
        LLVMValueType ty = sign == 0 ? LLVMValueType.INT : LLVMValueType.CHAR;
        if (constDef.getType() == 1){
            int cnt = functionCnt.getCnt();
            //填表 理论上普通变量不需要用到mlt,但这里还是为了统一规格进行填表操作
            Symbol symbol = manager.findDefinedVar(constDef.getiDent().getTokenValue(),symbolTable);
            symbol.reg = cnt;
            //申请空间
            AllocaInstr allocaInstr = new AllocaInstr(cnt,ty);
            instructions.add(allocaInstr);
            //获得初值并对其种类
            RegType reg;
            int result = 1;
            if (ty == LLVMValueType.INT) {
                result = constDef.getConstInitVal().getSingleConstExp().getIntValue(symbolTable);
                reg = new RegType(constDef.getConstInitVal().getSingleConstExp().getIntValue(symbolTable), RegType.Type.CONST, ty);
            } else {
                ConstInitVal constInitVal = constDef.getConstInitVal();
                if (constInitVal.getType() == 1) {
                    String s = constInitVal.getSingleConstExp().getAddExp().getMulExp().getUnaryExp().getPrimaryExp().getCharacter().getCharacter().getTokenValue();
                    result = s.charAt(1);
                }
                else {
                    result = constDef.getConstInitVal().getSingleConstExp().getIntValue(symbolTable);
                }
                reg =  new RegType(result, RegType.Type.CONST, ty);
            }
            reg = UniformTy1(reg,ty,instructions);
            //存储初值
            StoreInstr storeInstr = new StoreInstr(ty,reg,ty,cnt);
            instructions.add(storeInstr);
            //填表
            if (sign == 0) {
                symbol.IntValue = result;
            } else {
                symbol.CharValue = (char) result;
            }
        } else {
            LLVMValueType ty1 = sign == 0 ? LLVMValueType.INT_ARRAY : LLVMValueType.CHAR_ARRAY;
            //计算大小
            int size = constDef.getConstExp().getIntValue(symbolTable);
            int cnt = functionCnt.getCnt();
            //将指针所在寄存器号填入符号表 并填入大小相关信息
            Symbol symbol = manager.findDefinedVar(constDef.getiDent().getTokenValue(),symbolTable);
            symbol.reg = cnt;
            symbol.arraySize = size;
            //申请空间
            AllocaInstr allocaInstr = new AllocaInstr(cnt,ty1,size);
            instructions.add(allocaInstr);
            //生成指令赋初值
            ArrayList<RegType> initvals = genInstrFromConstInitVal(constDef.getConstInitVal());
            for (int i = 0;i < initvals.size();i++){
                RegType ptr = getPointer(constDef.getiDent().getTokenValue(),new RegType(i, RegType.Type.CONST,LLVMValueType.INT));
                RegType op_to_store = UniformTy1(initvals.get(i),ty,instructions);
                StoreInstr storeInstr = new StoreInstr(ty,op_to_store,ty,ptr.number);
                instructions.add(storeInstr);
            }
            //填表
            ArrayList<Integer> result = new ArrayList<>();
            for (RegType op: initvals){
                result.add(op.number);
            }
            symbol.IntArrayValue = result;
        }
    }

    private ArrayList<RegType> genInstrFromConstInitVal(ConstInitVal constInitVal) {
        ArrayList<RegType> result = new ArrayList<>();
        if (constInitVal.getType() == 3){
            String s = constInitVal.getStringConst().getTokenValue();
            ArrayList<Integer> tmp_re=turnString(s,s.length()-1);
            for (Integer i : tmp_re){
                result.add(new RegType(i, RegType.Type.CONST,LLVMValueType.CHAR));
            }
            return result;
        } else if (constInitVal.getType() ==  2){
            //在此处一律先计算为i32,因为之后store时会有类型转换
            for (ConstExp cExp : constInitVal.getConstExpArrayList()){
                int op_value = cExp.getIntValue(symbolTable);
                result.add(new RegType(op_value, RegType.Type.CONST,LLVMValueType.INT));
            }
            return result;
        }
        return null;
    }

    private void AnalyzePrintString(String printString, ArrayList<LLVMValueType> types, ArrayList<String> strings, ArrayList<Integer> signs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1 ;i < printString.length()-1;i++){
            sb.append(printString.charAt(i));
        }
        printString = sb.toString();
        sb = new StringBuilder();
        for (int i = 0 ;i < printString.length();i++){
            char c = printString.charAt(i);
            if (i == printString.length() - 1){
                sb.append(c);
                signs.add(1);
                strings.add(sb.toString());
                sb = new StringBuilder();
                break;
            }
            if (c == '%' && printString.charAt(i+1) == 'd'){
                i++;
                if (!sb.toString().isEmpty()){
                    strings.add(sb.toString());
                    sb = new StringBuilder();
                    signs.add(1);
                }
                types.add(LLVMValueType.INT);
                signs.add(0);
            } else if (c == '%' && printString.charAt(i+1) == 'c') {
                i++;
                if (!sb.toString().isEmpty()){
                    strings.add(sb.toString());
                    sb = new StringBuilder();
                    signs.add(1);
                }
                types.add(LLVMValueType.CHAR);
                signs.add(0);
            } else {
                sb.append(c);
            }
        }
        if (!sb.toString().isEmpty()){
            signs.add(1);
            strings.add(sb.toString());
        }
    }
    public int calcStringLen(String stringConst){
        int count = 0;
        for (int i = 0; i < stringConst.length(); i++){
            if (i != stringConst.length()-1 && stringConst.charAt(i) == '\\' && stringConst.charAt(i+1) == 'n'){
                count++;
                i++;
            } else {
                count++;
            }
        }
        //"00"
        return count + 1;
    }

    public RegType getPointer2(String name,RegType index,VarDimType mdt){
        LLVMValueType typ = LLVMValueType.CHAR_ARRAY;
        int cnt = functionCnt.getCnt();
        GetElementPtrInstr getElementPtrInstr = new GetElementPtrInstr(cnt,mdt,name,index);
        instructions.add(getElementPtrInstr);
        return new RegType(cnt, RegType.Type.REGISTER,typ);
    }

    private RegType genInstrFromLval_addr(LVal lVal) {
        RegType regType = genInstrFromExp(lVal.getExp());
        return getPointer(lVal.getiDent().getTokenValue(),regType);
    }



    private void genInstrFromVarDecl(VarDecl varDecl) {
        ArrayList<VarDef> varDefArrayList = varDecl.getVarDefArrayList();

        String BType = varDecl.getBType().getTokenValue();
        LLVMValueType type1;

        for (VarDef varDef : varDefArrayList) {
            symbolTable.getDefinedVar(varDef.getiDent().getTokenValue()).isValid = true;
            if (varDef.getType() == 1) {
                if (BType.equals("int")) { type1 = LLVMValueType.INT; }
                else if (BType.equals("char")){ type1 = LLVMValueType.CHAR; }
                else {
                    type1 = null;
                    System.out.println("error");
                }//cannot reach here
                int cnt = functionCnt.getCnt();
                AllocaInstr instr = new AllocaInstr(cnt,type1); //getCnt()分配寄存器
                Symbol symbol = symbolTable.getDefinedVar(varDef.getiDent().getTokenValue());
                symbol.arraySize = -1;
                symbol.reg = cnt;
                this.instructions.add(instr);
            } else if (varDef.getType() == 2) {
                if (BType.equals("int")) { type1 = LLVMValueType.INT_ARRAY; }
                else if (BType.equals("char")) { type1 = LLVMValueType.CHAR_ARRAY; }
                else {
                    type1 = null;
                    System.out.println("error");
                }//cannot reach here
                int cnt = functionCnt.getCnt();
                AllocaInstr instr = new AllocaInstr(cnt,type1,varDef.getConstExp().getIntValue(symbolTable)); //getCnt()分配寄存器
                Symbol symbol = symbolTable.getDefinedVar(varDef.getiDent().getTokenValue());
                symbol.arraySize = varDef.getConstExp().getIntValue(symbolTable);
                symbol.reg = cnt;//补充符号表分配给定义局部变量的寄存器号
                this.instructions.add(instr);
            } else if (varDef.getType() == 3) {
                if (BType.equals("int")) { type1 = LLVMValueType.INT; }
                else if (BType.equals("char")){ type1 = LLVMValueType.CHAR; }
                else {
                    type1 = null;
                    System.out.println("error");
                }//cannot reach here
                int cnt = functionCnt.getCnt();
                AllocaInstr instr = new AllocaInstr(cnt,type1); //getCnt()分配寄存器
                Symbol symbol = symbolTable.getDefinedVar(varDef.getiDent().getTokenValue());
                symbol.arraySize = -1;
                symbol.reg = cnt;
                this.instructions.add(instr);
                RegType regType = genInstrFromInitVal(varDef.getInitVal()).get(0);
                regType = UniformTy1(regType,type1,instructions);
                StoreInstr storeInstr = new StoreInstr(type1,regType,type1,cnt);
                instructions.add(storeInstr);
            } else {
                LLVMValueType storeType = LLVMValueType.INT;
                if (BType.equals("int")) {
                    type1 = LLVMValueType.INT_ARRAY;
                    storeType = LLVMValueType.INT;
                }
                else if (BType.equals("char")) {
                    type1 = LLVMValueType.CHAR_ARRAY;
                    storeType = LLVMValueType.CHAR;
                }
                else {
                    type1 = null;
                    System.out.println("error");
                }//cannot reach here
                int cnt = functionCnt.getCnt();
                AllocaInstr instr = new AllocaInstr(cnt,type1,varDef.getConstExp().getIntValue(symbolTable)); //getCnt()分配寄存器
                Symbol symbol = symbolTable.getDefinedVar(varDef.getiDent().getTokenValue());
                symbol.arraySize = varDef.getConstExp().getIntValue(symbolTable);
                symbol.reg = cnt;//补充符号表分配给定义局部变量的寄存器号
                this.instructions.add(instr);
                ArrayList<RegType> regTypes = genInstrFromInitVal(varDef.getInitVal());
                for (int i = 0; i < regTypes.size(); i++){
                    RegType op_to_store = UniformTy1(regTypes.get(i),type1,instructions);
                    RegType ptr = getPointer(varDef.getiDent().getTokenValue(),new RegType(i, RegType.Type.CONST,LLVMValueType.INT));
                    StoreInstr storeInstr = new StoreInstr(storeType,op_to_store,storeType,ptr.number);
                    instructions.add(storeInstr);
                }
            }
        }
    }

    private ArrayList<RegType> genInstrFromInitVal(InitVal initVal) {
        ArrayList<RegType> regTypes = new ArrayList<>();
        if (initVal.getType() == 3){
            String s = initVal.getStringConst().getTokenValue();
            ArrayList<Integer> integers = turnString(s,s.length()-1);
            for (Integer i : integers){
                regTypes.add(new RegType(i, RegType.Type.CONST,LLVMValueType.INT));
            }
            return regTypes;
        } else if (initVal.getType() == 2) {
            for (Exp exp : initVal.getExpressions()){
                regTypes.add(genInstrFromExp(exp));
            }
            return regTypes;
        } else {
            regTypes.add(genInstrFromExp(initVal.getExp()));
            return regTypes;
        }


    }

    private RegType genInstrFromExp(Exp exp) {
        return UniformTy1(genInstrFromAddExp(exp.getAddExp()),LLVMValueType.INT,instructions);
    }

    private RegType genInstrFromAddExp(AddExp addExp) {
        if (addExp.getType() == 1){
            return genInstrFromMulExp(addExp.getMulExp());
        } else {
            RegType r1 = genInstrFromAddExp(addExp.getAddExp());
            RegType r2 = genInstrFromMulExp(addExp.getMulExp());
            ArrayList<RegType> regTypes = UniformTy(r1,r2);
            r1 = regTypes.get(0);
            r2 = regTypes.get(1);
            if (addExp.getAddOrMinus().getTokenValue().equals("+")){
                int cnt = functionCnt.getCnt();
                CalcInstr calcInstr = new CalcInstr(cnt, CalcInstr.CalcType.ADD,LLVMValueType.INT,r1,r2);
                this.instructions.add(calcInstr);
                return new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT);
            } else {
                int cnt = functionCnt.getCnt();
                CalcInstr calcInstr = new CalcInstr(cnt, CalcInstr.CalcType.SUB,LLVMValueType.INT,r1,r2);
                this.instructions.add(calcInstr);
                return new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT);
            }
        }
    }

    private ArrayList<RegType> UniformTy(RegType r1, RegType r2) {
        ArrayList<RegType> new_reg = new ArrayList<>();
        if (r1.valueType != LLVMValueType.INT){
            int cnt = functionCnt.getCnt();
            ZextInstr zextInstr = new ZextInstr(cnt,r1.valueType,r1,LLVMValueType.INT);
            new_reg.add(new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT));
            this.instructions.add(zextInstr);
        } else {
            new_reg.add(r1);
        }
        if (r2.valueType != LLVMValueType.INT){
            int cnt = functionCnt.getCnt();
            ZextInstr zextInstr = new ZextInstr(cnt,r2.valueType,r2,LLVMValueType.INT);
            new_reg.add(new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.CHAR));
            this.instructions.add(zextInstr);
        } else {
            new_reg.add(r2);
        }
        return new_reg;
    }

    private RegType UniformTy1(RegType regType, LLVMValueType funcReturnType, ArrayList<LLVMInstr> instructions) {
        if (regType.valueType == LLVMValueType.CHAR && funcReturnType == LLVMValueType.INT){
            int cnt = functionCnt.getCnt();
            ZextInstr zextInstr = new ZextInstr(cnt,LLVMValueType.CHAR,regType,LLVMValueType.INT);
            RegType result = new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT);
            instructions.add(zextInstr);
            return result;
        } else if (regType.valueType == LLVMValueType.INT && funcReturnType == LLVMValueType.CHAR){
            int cnt = functionCnt.getCnt();
            TruncInstr truncInstr = new TruncInstr(cnt,LLVMValueType.INT,regType,LLVMValueType.CHAR);
            RegType result = new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.CHAR);
            instructions.add(truncInstr);
            return result;
        } else if (regType.valueType == LLVMValueType.COMPARE_RESULT && funcReturnType == LLVMValueType.INT) {
            int cnt = functionCnt.getCnt();
            ZextInstr zextInstr = new ZextInstr(cnt,LLVMValueType.COMPARE_RESULT,regType,LLVMValueType.INT);
            RegType result = new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT);
            instructions.add(zextInstr);
            return result;
        } else if (regType.valueType == LLVMValueType.INT && funcReturnType == LLVMValueType.COMPARE_RESULT){
            int cnt = functionCnt.getCnt();
            TruncInstr truncInstr = new TruncInstr(cnt,LLVMValueType.INT,regType,LLVMValueType.COMPARE_RESULT);
            RegType result = new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.COMPARE_RESULT);
            instructions.add(truncInstr);
            return result;
        } else {
            return regType;
        }
    }

    private RegType genInstrFromMulExp(MulExp mulExp) {
        if (mulExp.getType() == 1){
            return genInstrFromUnaryExp(mulExp.getUnaryExp());
        } else {
            RegType r1 = genInstrFromMulExp(mulExp.getMulExp());
            RegType r2 = genInstrFromUnaryExp(mulExp.getUnaryExp());
            ArrayList<RegType> newop=UniformTy(r1,r2);
            r1 = newop.get(0);
            r2 = newop.get(1);
            CalcInstr calcInstr;
            int cnt = functionCnt.getCnt();
            if (mulExp.getOpCode().getTokenValue().equals("*")){
                calcInstr = new CalcInstr(cnt, CalcInstr.CalcType.MUL,LLVMValueType.INT,r1,r2);
            } else if (mulExp.getOpCode().getTokenValue().equals("/")){
                calcInstr = new CalcInstr(cnt, CalcInstr.CalcType.SDIV,LLVMValueType.INT,r1,r2);
            } else {
                calcInstr = new CalcInstr(cnt, CalcInstr.CalcType.SREM,LLVMValueType.INT,r1,r2);
            }
            this.instructions.add(calcInstr);
            return new RegType(cnt,RegType.Type.REGISTER,LLVMValueType.INT);
        }
    }

    private RegType genInstrFromUnaryExp(UnaryExp unaryExp) {
        if (unaryExp.getType() == 1) {
            return genInstrFromPrimaryExp(unaryExp.getPrimaryExp());
        } else if (unaryExp.getType() == 2) {
            ArrayList<RegType> rps_ops = new ArrayList<>();
            Symbol callFunc = manager.getTableHashMap().get(1).getDefinedVar(unaryExp.getiDent().getTokenValue());
            String bType = callFunc.bType;
            ArrayList<FuncFParam> params = callFunc.paramTypeList;
            ArrayList<LLVMValueType> arg_tys = new ArrayList<>();
            boolean isVoid = bType.equals("void");
            //returnValue
            LLVMValueType returnType;
            if (bType.equals("int")){
                returnType = LLVMValueType.INT;
            } else if (bType.equals("char")) {
                returnType = LLVMValueType.CHAR;
            } else {
                returnType = LLVMValueType.VOID;
            }
            //参数表类型
            for (FuncFParam param : params){
                if (param.getBType().getTokenValue().equals("char") && param.getType() == 2){ //CHARDIM0
                    arg_tys.add(LLVMValueType.CHAR);
                } else if (param.getBType().getTokenValue().equals("char") && param.getType() == 1) {
                    arg_tys.add(LLVMValueType.CHAR_ARRAY);
                } else if (param.getBType().getTokenValue().equals("int") && param.getType() == 2) {
                    arg_tys.add(LLVMValueType.INT);
                }else if (param.getBType().getTokenValue().equals("int") && param.getType() == 1) {
                    arg_tys.add(LLVMValueType.INT_ARRAY);
                }
            }
            //实参
            FuncRParams funcRParams = unaryExp.getfParams();
            if (funcRParams != null){
                ArrayList<Exp> fParam_exps = funcRParams.getExpArrayList();
                for (int i = 0;i < fParam_exps.size();i++){
                    RegType op = UniformTy1(genInstrFromExp(fParam_exps.get(i)),arg_tys.get(i),instructions);
                    rps_ops.add(op);
                }
            }
            int cnt = functionCnt.getCnt();
            CallInstr callInst = new CallInstr(isVoid, cnt ,unaryExp.getiDent().getTokenValue(),returnType,arg_tys,rps_ops);
            RegType temp = new RegType(cnt, RegType.Type.REGISTER,returnType);
            this.instructions.add(callInst);
            //当返回值存在且为非int时，需要类型转化。即所有函数返回结果为I32类型
            if (!isVoid){
                int cnt1 = functionCnt.getCnt();
                if (temp.valueType != LLVMValueType.INT){
                    int cnt2 = functionCnt.getCnt();
                    ZextInstr zextInst = new ZextInstr(cnt2,temp.valueType,temp,LLVMValueType.INT);
                    this.instructions.add(zextInst);
                    temp = new RegType(cnt2, RegType.Type.REGISTER,LLVMValueType.INT);
                }
            }
            return temp;

        } else {
            RegType reg = genInstrFromUnaryExp(unaryExp.getUnaryExp());
            reg = UniformTy1(reg,LLVMValueType.INT,instructions);
            int cnt2 = functionCnt.getCnt();
            switch (unaryExp.getUnaryOp().getT().getTokenValue()) {
                case "+": {
                    RegType zero = new RegType(0, RegType.Type.CONST, LLVMValueType.INT);
                    CalcInstr calcInstr = new CalcInstr(cnt2, CalcInstr.CalcType.ADD, LLVMValueType.INT, zero, reg);
                    this.instructions.add(calcInstr);
                    return new RegType(cnt2, RegType.Type.REGISTER,LLVMValueType.INT);
                }
                case "-": {
                    RegType zero = new RegType(0, RegType.Type.CONST, LLVMValueType.INT);
                    CalcInstr calcInstr = new CalcInstr(cnt2, CalcInstr.CalcType.SUB, LLVMValueType.INT, zero, reg);
                    this.instructions.add(calcInstr);
                    return new RegType(cnt2, RegType.Type.REGISTER,LLVMValueType.INT);
                }
                case "!": {
                    RegType zero = new RegType(0, RegType.Type.CONST, LLVMValueType.INT);
                    CmpInstr cmpInstr = new CmpInstr(cnt2, CmpInstr.Cmp_Cond.EQ, LLVMValueType.INT, zero, reg);
                    RegType cmp_re = new RegType(cnt2, RegType.Type.REGISTER, LLVMValueType.COMPARE_RESULT);
                    ZextInstr zextInstr = new ZextInstr(cnt2 + 1, LLVMValueType.COMPARE_RESULT, cmp_re, LLVMValueType.INT);
                    instructions.add(cmpInstr);
                    instructions.add(zextInstr);
                    break;
                }
            }
            return new RegType(functionCnt.getCnt(), RegType.Type.REGISTER,LLVMValueType.INT);
        }
    }

    private RegType genInstrFromPrimaryExp(PrimaryExp primaryExp) {
        if (primaryExp.getType() == 1){
            return genInstrFromExp(primaryExp.getExp());
        } else if (primaryExp.getType() == 2) { // LVal
            return genInstrFromLval_value(primaryExp.getlVal());
        } else if (primaryExp.getType() == 3) { //num
            int result = Integer.parseInt(primaryExp.getNumber().getIntConst().getTokenValue());
            return new RegType(result, RegType.Type.CONST,LLVMValueType.INT);
        } else {
            if (primaryExp.getCharacter().getCharacter().getTokenValue().length() == 3) {
                int result = primaryExp.getCharacter().getCharacter().getTokenValue().charAt(1);
                return new RegType(result, RegType.Type.CONST, LLVMValueType.INT);
            } else {
                int result;
                String s = primaryExp.getCharacter().getCharacter().getTokenValue();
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
                return new RegType(result, RegType.Type.CONST, LLVMValueType.INT);
            }
        }
    }

    private RegType genInstrFromLval_value(LVal lVal) {
        if (lVal.getType() == 1){
            Symbol symbol = manager.findDefinedVar(lVal.getiDent().getTokenValue(),symbolTable);
            LLVMValueType bType = symbol.bType.equals("int") ? LLVMValueType.INT : LLVMValueType.CHAR;
            //数组指针调用
            if (symbol.type == 1){
                return getPointer(lVal.getiDent().getTokenValue(),new RegType(0, RegType.Type.CONST,LLVMValueType.INT));
            }
            //普通一维指令 直接load值
            LoadInstr loadInstr;
            int cnt = functionCnt.getCnt();
            if (symbol.tableId == 1){
                loadInstr = new LoadInstr(cnt,bType,bType,lVal.getiDent().getTokenValue());
            }else{
                loadInstr = new LoadInstr(cnt,bType,bType,symbol.reg);

            }
            RegType temp=new RegType(cnt, RegType.Type.REGISTER,bType);
            this.instructions.add(loadInstr);
            return temp;
        } else{
            //获取基本信息
            Symbol stn = manager.findDefinedVar(lVal.getiDent().getTokenValue(),symbolTable);
            LLVMValueType ty = stn.bType.equals("int") ? LLVMValueType.INT : LLVMValueType.CHAR;
            RegType index = genInstrFromExp(lVal.getExp());
            //获得地址
            RegType ptr= getPointer(lVal.getiDent().getTokenValue(),index);
            //加载值
            int cnt = functionCnt.getCnt();
            LoadInstr loadInstr = new LoadInstr (cnt,ty,ty,ptr.number);
            RegType load_reg = new RegType(cnt, RegType.Type.REGISTER,ty);
            this.instructions.add(loadInstr);
            return load_reg;
        }
    }

    private RegType getPointer(String name, RegType regType) {
        Symbol symbol = manager.findDefinedVar(name,symbolTable);
        LLVMValueType typ = symbol.bType.equals("char") ? LLVMValueType.CHAR_ARRAY : LLVMValueType.INT_ARRAY;
        LLVMValueType ty1 = symbol.bType.equals("char") ? LLVMValueType.CHAR : LLVMValueType.INT;
        VarDimType varDimType = new VarDimType(ty1,symbol.arraySize);
        if (symbol.tableId == 1){
            int cnt = functionCnt.getCnt();
            GetElementPtrInstr getElementPtrIr = new GetElementPtrInstr(cnt,varDimType,name,regType);
            instructions.add(getElementPtrIr);
            return new RegType(cnt, RegType.Type.REGISTER,typ);
        } else if (symbol.arraySize != -1){
            int cnt = functionCnt.getCnt();
            GetElementPtrInstr getElementPtrIr = new GetElementPtrInstr(cnt,varDimType,symbol.reg,regType);
            instructions.add(getElementPtrIr);
            return new RegType(cnt, RegType.Type.REGISTER,typ);
        } else {
            int cnt = functionCnt.getCnt();
            GetElementPtrInstr getElementPtrIr = new GetElementPtrInstr(cnt,varDimType.valueType,symbol.reg,regType);
            instructions.add(getElementPtrIr);
            return new RegType(cnt, RegType.Type.REGISTER,typ);
        }
    }


    public ArrayList<Integer> turnString(String s,int size) {
        ArrayList<Integer> re=new ArrayList<>();
        for (int i = 1;i <= s.length() - 2;i++){
            re.add((int) s.charAt(i));
        }
        for (int i = s.length()-2;i < size;i++) {
            re.add(0);
        }
        return re;
    }

    public void setForLabel(int forStmt2, int endFor) {
        curLabel = forStmt2;
        nextLabel = endFor;
    }
}
