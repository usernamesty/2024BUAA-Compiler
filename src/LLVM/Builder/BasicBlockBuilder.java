package LLVM.Builder;

import LLVM.Func.FuncRegCnt;
import LLVM.Instruction.*;
import LLVM.LLVMBasicBlock;
import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;
import LLVM.Type.VarDimType;
import frontend.AST.*;
import frontend.AST.Decl.Decl;
import frontend.AST.Exp.*;
import frontend.AST.Val.LVal;
import frontend.Symbol;
import frontend.SymbolTable;

import java.util.ArrayList;
import java.util.Collection;

import static LLVM.Builder.BlockCnt.blockCnt; //获得符号表的计数
import static LLVM.Builder.BlockCnt.labelNum;
import static frontend.SymbolManager.manager;

public class BasicBlockBuilder {
    private int type;
    private Block block = null;
    private ArrayList<LLVMBasicBlock> basicBlocks = new ArrayList<>();
    private SymbolTable symbolTable;
    private FuncRegCnt functionCnt; // 函数变量名计数器
    private String funcType;
    private Stmt ifstmt;
    private Stmt forStmt;
    private int forCurLabel = -1;
    private int nextLabel = -1;


    public BasicBlockBuilder(String funcType,Block block,FuncRegCnt cnt) {
        type = 1;
        this.block = block;
        blockCnt++;
        symbolTable = manager.getSymbolTable(blockCnt);
        functionCnt = cnt;
        this.funcType = funcType;
    }

    public BasicBlockBuilder(String funcType,Stmt stmt,FuncRegCnt cnt,int type) {
        if (type == 2) {
            this.ifstmt = stmt;
        } else {
            this.forStmt = stmt;
        }
        this.type = type;
        symbolTable = manager.getSymbolTable(blockCnt);
        functionCnt = cnt;
        this.funcType = funcType;
    }

    public ArrayList<LLVMBasicBlock> getNewBasicBlocks() {
        ArrayList<BlockItem> items = block.getBlockItems();
        int pos = 0;
        while (pos < items.size()) {
            BlockItem item = items.get(pos);
            BasicBlockBuilder bd = null;
            if (item.getType() == 2 && item.getStmt().getType() == 3) { //是块类，要解析的元素是块类，会返回一个基本块列表
                Stmt stmt = item.getStmt();
                bd = new BasicBlockBuilder(this.funcType,stmt.getBlock(),this.functionCnt);
                bd.setForLabel(forCurLabel,nextLabel);
                this.basicBlocks.addAll(bd.getNewBasicBlocks());
                pos++;
            } else if (item.getType() == 2 && item.getStmt().getType() == 4) { //If
                buildBasicBlocksFromIf(item.getStmt());
                pos++;
            } else if (item.getType() == 2 && item.getStmt().getType() == 5) { //For
                buildBasicBlocksFromFor(item.getStmt());
                pos++;
            } else { // 说明将要解析的元素是指令，一直解析直到元素末尾或遇到块类元素
                LLVMBasicBlock basicBlock = new LLVMBasicBlock("NO NAME",labelNum++);//分配label标签号
                while (pos < items.size()) {
                    BlockItem curBlockItem = this.block.getBlockItems().get(pos);
                    if (curBlockItem.getType() == 2 && curBlockItem.getStmt().getType() == 3) {
                        break;
                    } else if (curBlockItem.getType() == 2 && curBlockItem.getStmt().getType() == 4) {
                        break;
                    } else if (curBlockItem.getType() == 2 && curBlockItem.getStmt().getType() == 5) {
                        break;
                    }
                    InstrBuilder irInstructionBuilder = new InstrBuilder(this.funcType,basicBlock, curBlockItem,this.symbolTable,functionCnt);
                    irInstructionBuilder.setForLabel(forCurLabel,nextLabel);
                    ArrayList<LLVMInstr> temp = irInstructionBuilder.genLLVMInstr();
                    if (temp != null && !temp.isEmpty()) {
                        basicBlock.addAllInstr(temp);
                    }
                    pos++;
                }
                this.basicBlocks.add(basicBlock);
            }

        }
        return this.basicBlocks;
    }

    private ArrayList<LLVMBasicBlock> genIrBasicBlock() {
        if (this.type == 1) {
            return getNewBasicBlocks();
        } else if (type == 2) {
            return buildBasicBlocksFromIf(this.ifstmt);
        } else {
            return buildBasicBlocksFromFor(this.forStmt);
        }
    }
    private ArrayList<LLVMBasicBlock> buildBasicBlocksFromIf(Stmt stmt) {
        LLVMBasicBlock ifCondBlock = new LLVMBasicBlock("",labelNum++);
        LLVMBasicBlock ifStmtBlock = new LLVMBasicBlock("",labelNum++);
        LLVMBasicBlock elseStmtBlock = new LLVMBasicBlock("",labelNum++);

        buildBasicBlockFromCond(stmt.getIf_cond(),ifStmtBlock,elseStmtBlock,ifCondBlock);

        basicBlocks.add(ifStmtBlock);
        //处理ifStmt
        BasicBlockBuilder builder = null;
        Stmt ifStmt = stmt.getIf_stmt();
        if (ifStmt.getType() == 3) {
            builder = new BasicBlockBuilder(funcType,ifStmt.getBlock(),functionCnt);
            builder.setForLabel(this.forCurLabel,this.nextLabel);
            this.basicBlocks.addAll(builder.genIrBasicBlock());

        }
        else if (ifStmt.getType() == 4) {
            builder = new BasicBlockBuilder(funcType,ifStmt,functionCnt,2);
            builder.setForLabel(this.forCurLabel,this.nextLabel);
            this.basicBlocks.addAll(builder.genIrBasicBlock());
        }
        else if (ifStmt.getType() == 5) {
            builder = new BasicBlockBuilder(funcType,ifStmt,functionCnt,3);
            builder.setForLabel(this.forCurLabel,this.nextLabel);
            this.basicBlocks.addAll(builder.genIrBasicBlock());
        }
        else {
            InstrBuilder instructionBuilder = new InstrBuilder(funcType,ifStmtBlock,new BlockItem(ifStmt),symbolTable,functionCnt);
            instructionBuilder.setForLabel(forCurLabel,nextLabel);
            ArrayList<LLVMInstr> temp = instructionBuilder.genLLVMInstr();
            if (temp != null && !temp.isEmpty()) {
                ifStmtBlock.addAllInstr(temp);
            }
        }

        ifStmtBlock = basicBlocks.get(basicBlocks.size() - 1);

        //处理elseStmt

        if (stmt.getElse_sign() != null) {
            this.basicBlocks.add(elseStmtBlock);
            BasicBlockBuilder builder1 = null;
            Stmt elseStmt = stmt.getElse_stmt();
            if (elseStmt.getType() == 3) {
                //this.basicBlocks.add(elseStmtBlock);
                builder1 = new BasicBlockBuilder(funcType,elseStmt.getBlock(),functionCnt);
                builder1.setForLabel(this.forCurLabel,this.nextLabel);
                this.basicBlocks.addAll(builder1.genIrBasicBlock());
            }
            else if (elseStmt.getType() == 4) {
                //this.basicBlocks.add(elseStmtBlock);
                builder1 = new BasicBlockBuilder(funcType,elseStmt,functionCnt,2);
                builder1.setForLabel(this.forCurLabel,this.nextLabel);
                this.basicBlocks.addAll(builder1.genIrBasicBlock());
            }
            else if (elseStmt.getType() == 5) {
                //this.basicBlocks.add(elseStmtBlock);
                builder1 = new BasicBlockBuilder(funcType,elseStmt,functionCnt,3);
                builder1.setForLabel(this.forCurLabel,this.nextLabel);
                this.basicBlocks.addAll(builder1.genIrBasicBlock());
            }
            else {
                InstrBuilder instructionBuilder = new InstrBuilder(funcType,elseStmtBlock,new BlockItem(elseStmt),symbolTable,functionCnt);
                instructionBuilder.setForLabel(this.forCurLabel,this.nextLabel);
                ArrayList<LLVMInstr> temp = instructionBuilder.genLLVMInstr();
                if (temp != null && !temp.isEmpty()) {
                    elseStmtBlock.addAllInstr(temp);
                }
            }
            LLVMBasicBlock next = new LLVMBasicBlock("",labelNum++);
            basicBlocks.get(basicBlocks.size() - 1).addInstr(new BrInstr(new RegType(next.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL)));
            basicBlocks.add(next);
            ifStmtBlock.addInstr(new BrInstr(new RegType(next.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL)));
        } else {
//            LLVMBasicBlock elseStmtLastBlock = this.basicBlocks.get(basicBlocks.size() - 1);
//            elseStmtLastBlock.addInstr(new BrInstr(new RegType(next.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL)));
            basicBlocks.add(elseStmtBlock);
            ifStmtBlock.addInstr(new BrInstr(new RegType(elseStmtBlock.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL)));
        }
        //ifStmt执行结束要跳到下一个块
        return this.basicBlocks;
    }



    private void buildBasicBlockFromCond(Cond ifCond, LLVMBasicBlock ifStmtBlock, LLVMBasicBlock elseStmtBlock, LLVMBasicBlock ifCondBlock) {
        buildBasicBlockFromLOrExp(ifCond.getlOrExp(),ifStmtBlock,elseStmtBlock, ifCondBlock);
    }

    private void buildBasicBlockFromLOrExp(LOrExp lOrExp, LLVMBasicBlock ifStmtBlock, LLVMBasicBlock elseStmtBlock, LLVMBasicBlock ifCondBlock) {
        if (lOrExp.getType() == 1) {
            buildBasicBlockFromLAndExp(lOrExp.getlAndExp(),ifStmtBlock,elseStmtBlock, ifCondBlock);
        } else {
            LLVMBasicBlock newBlock = new LLVMBasicBlock("",labelNum++);
            buildBasicBlockFromLOrExp(lOrExp.getlOrExp(),ifStmtBlock,newBlock, ifCondBlock);
            buildBasicBlockFromLAndExp(lOrExp.getlAndExp(),ifStmtBlock,elseStmtBlock, newBlock);

        }
    }

    private void buildBasicBlockFromLAndExp(LAndExp lAndExp, LLVMBasicBlock ifStmtBlock, LLVMBasicBlock elseStmtBlock, LLVMBasicBlock ifCondBlock) {
        if (lAndExp.getType() == 1) {
            buildBasicBlockFromEqExp(lAndExp.getEqExp(),ifStmtBlock,elseStmtBlock, ifCondBlock);
        } else {
            LLVMBasicBlock newBlock = new LLVMBasicBlock("",labelNum++);
            buildBasicBlockFromLAndExp(lAndExp.getlAndExp(),newBlock,elseStmtBlock, ifCondBlock);
            buildBasicBlockFromEqExp(lAndExp.getEqExp(),ifStmtBlock,elseStmtBlock, newBlock);
        }
    }

    private void buildBasicBlockFromEqExp(EqExp eqExp, LLVMBasicBlock ifStmtBlock, LLVMBasicBlock elseStmtBlock, LLVMBasicBlock ifCondBlock) {
        ArrayList<LLVMInstr> instructions = new ArrayList<>();
        RegType op_compare = calcEqExp(eqExp,instructions,0);
        RegType label_ifStmt = new RegType(ifStmtBlock.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL);
        RegType label_elseStmt = new RegType(elseStmtBlock.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL);
        BrInstr brInstr = new BrInstr(op_compare,label_ifStmt,label_elseStmt);
        instructions.add(brInstr);
        ifCondBlock.addAllInstr(instructions);
        basicBlocks.add(ifCondBlock);
    }

    private RegType calcEqExp(EqExp eqExp, ArrayList<LLVMInstr> instructions, int i) {
        if (eqExp.getType() == 1){
            RegType op1 = buildBasicBlockFromRelExp(eqExp.getRelExp(),instructions);
            if (i == 0){
                RegType zero = new RegType(0, RegType.Type.CONST,LLVMValueType.INT);
                //对齐
                ArrayList<RegType> newOp = UniformTy(op1,zero,instructions);
                op1 = newOp.get(0);
                zero = newOp.get(1);
                int cnt = functionCnt.getCnt();
                //比较操作
                RegType op_compare = new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.COMPARE_RESULT);
                CmpInstr cmpInstr = new CmpInstr(cnt, CmpInstr.Cmp_Cond.NEQ,LLVMValueType.INT,op1,zero);
                //
                instructions.add(cmpInstr);
                return op_compare;
            } else {
                return op1;
            }
        } else {
            CmpInstr.Cmp_Cond cmpCond = (eqExp.getEqual_NotEqual().getTokenValue().equals("==")) ? CmpInstr.Cmp_Cond.EQ : CmpInstr.Cmp_Cond.NEQ;
            RegType re_left = calcEqExp(eqExp.getEqExp(),instructions,1);
            RegType re_right = buildBasicBlockFromRelExp(eqExp.getRelExp(),instructions);
            //对齐
            ArrayList<RegType> newOp = UniformTy(re_left,re_right,instructions);
            re_left = newOp.get(0);
            re_right = newOp.get(1);
            int cnt = functionCnt.getCnt();
            //比较操作
            RegType op_compare = new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.COMPARE_RESULT);
            CmpInstr cmpInstr = new CmpInstr(cnt, cmpCond,LLVMValueType.INT,re_left,re_right);

            instructions.add(cmpInstr);
            return op_compare;
        }
    }

    private RegType buildBasicBlockFromRelExp(RelExp relExp, ArrayList<LLVMInstr> instructions) {
        if (relExp.getType() == 1){
            return genInstrFromAddExp(relExp.getAddExp(),instructions);
        } else {
            RegType reg_left = buildBasicBlockFromRelExp(relExp.getRelExp(),instructions);
            RegType reg_right = genInstrFromAddExp(relExp.getAddExp(),instructions);
            CmpInstr.Cmp_Cond cmpCond;
            switch (relExp.getCompare_sign().getTokenValue()) {
                case "<":
                    cmpCond = CmpInstr.Cmp_Cond.SLT;
                    break;
                case "<=":
                    cmpCond = CmpInstr.Cmp_Cond.SLE;
                    break;
                case ">":
                    cmpCond = CmpInstr.Cmp_Cond.SGT;
                    break;
                default:
                    cmpCond = CmpInstr.Cmp_Cond.SGE;
                    break;
            }
            //对齐类型
            ArrayList<RegType> newReg=UniformTy(reg_left,reg_right,instructions);
            reg_left = newReg.get(0);
            reg_right = newReg.get(1);
            int cnt = functionCnt.getCnt();
            RegType op_compare = new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.COMPARE_RESULT);
            CmpInstr cmpInstr = new CmpInstr(cnt, cmpCond,LLVMValueType.INT,reg_left,reg_right);
            instructions.add(cmpInstr);
            return op_compare;
        }
    }

    private RegType genInstrFromAddExp(AddExp addExp,ArrayList<LLVMInstr> instructions) {
        if (addExp.getType() == 1){
            return genInstrFromMulExp(addExp.getMulExp(),instructions);
        } else {
            RegType r1 = genInstrFromAddExp(addExp.getAddExp(),instructions);
            RegType r2 = genInstrFromMulExp(addExp.getMulExp(),instructions);
            ArrayList<RegType> regTypes = UniformTy(r1,r2,instructions);
            r1 = regTypes.get(0);
            r2 = regTypes.get(1);
            if (addExp.getAddOrMinus().getTokenValue().equals("+")){
                int cnt = functionCnt.getCnt();
                CalcInstr calcInstr = new CalcInstr(cnt, CalcInstr.CalcType.ADD,LLVMValueType.INT,r1,r2);
                instructions.add(calcInstr);
                return new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT);
            } else {
                int cnt = functionCnt.getCnt();
                CalcInstr calcInstr = new CalcInstr(cnt, CalcInstr.CalcType.SUB,LLVMValueType.INT,r1,r2);
                instructions.add(calcInstr);
                return new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT);
            }
        }
    }

    private RegType genInstrFromMulExp(MulExp mulExp,ArrayList<LLVMInstr> instructions) {
        if (mulExp.getType() == 1){
            return genInstrFromUnaryExp(mulExp.getUnaryExp(),instructions);
        } else {
            RegType r1 = genInstrFromMulExp(mulExp.getMulExp(),instructions);
            RegType r2 = genInstrFromUnaryExp(mulExp.getUnaryExp(),instructions);
            ArrayList<RegType> newop = UniformTy(r1,r2,instructions);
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
            instructions.add(calcInstr);
            return new RegType(cnt,RegType.Type.REGISTER,LLVMValueType.INT);
        }
    }

    private RegType genInstrFromUnaryExp(UnaryExp unaryExp,ArrayList<LLVMInstr> instructions) {
        if (unaryExp.getType() == 1) {
            return genInstrFromPrimaryExp(unaryExp.getPrimaryExp(),instructions);
        } else if (unaryExp.getType() == 2) {
            ArrayList<RegType> rps_ops = new ArrayList<>();
            Symbol callFunc = manager.getTableHashMap().get(1).getDefinedVar(unaryExp.getiDent().getTokenValue());
            String bType = callFunc.bType;
            ArrayList<FuncFParam> params = callFunc.paramTypeList;
            ArrayList<LLVMValueType> arg_tys = new ArrayList<>();
            boolean isVoid= bType.equals("void");
            LLVMValueType returnType;
            if (bType.equals("int")){
                returnType = LLVMValueType.INT;
            } else if (bType.equals("char")) {
                returnType = LLVMValueType.CHAR;
            } else {
                returnType = LLVMValueType.VOID;
            }
            FuncRParams funcRParams = unaryExp.getfParams();
            if (funcRParams!=null){
                ArrayList<Exp> fParam_exps = funcRParams.getExpArrayList();
                for (Exp exp : fParam_exps){
                    rps_ops.add(genInstrFromExp(exp,instructions));
                }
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
            }
            int cnt = functionCnt.getCnt();
            CallInstr callInst = new CallInstr(isVoid, cnt ,unaryExp.getiDent().getTokenValue(),returnType,arg_tys,rps_ops);
            RegType temp = new RegType(cnt, RegType.Type.REGISTER,returnType);
            instructions.add(callInst);
            //当返回值存在且为非int时，需要类型转化。即所有函数返回结果为I32类型
            if (!isVoid){
                int cnt1 = functionCnt.getCnt();
                if (temp.valueType != LLVMValueType.INT){
                    int cnt2 = functionCnt.getCnt();
                    ZextInstr zextInstr = new ZextInstr(cnt2,temp.valueType,temp,LLVMValueType.INT);
                    instructions.add(zextInstr);
                    temp = new RegType(cnt2, RegType.Type.REGISTER,LLVMValueType.INT);
                }
            }
            return temp;

        } else {
            RegType re = genInstrFromUnaryExp(unaryExp.getUnaryExp(),instructions);
            re = UniformTy1(re,LLVMValueType.INT,instructions);
            int cnt2 = functionCnt.getCnt();
            if (unaryExp.getUnaryOp().getT().getTokenValue().equals("+")){
                RegType zero = new RegType (0, RegType.Type.CONST,LLVMValueType.INT);
                CalcInstr calcInstr = new CalcInstr(cnt2, CalcInstr.CalcType.ADD,LLVMValueType.INT,zero,re);
                instructions.add(calcInstr);
                return new RegType(cnt2, RegType.Type.REGISTER,LLVMValueType.INT);
            } else if (unaryExp.getUnaryOp().getT().getTokenValue().equals("-")) {
                RegType zero = new RegType (0, RegType.Type.CONST,LLVMValueType.INT);
                CalcInstr calcInstr = new CalcInstr(cnt2, CalcInstr.CalcType.SUB,LLVMValueType.INT,zero,re);
                instructions.add(calcInstr);
                return new RegType(cnt2, RegType.Type.REGISTER,LLVMValueType.INT);
            } else if (unaryExp.getUnaryOp().getT().getTokenValue().equals("!")) {
                RegType zero = new RegType (0, RegType.Type.CONST,LLVMValueType.INT);
                CmpInstr cmpInstr = new CmpInstr(cnt2, CmpInstr.Cmp_Cond.EQ,LLVMValueType.INT,zero,re);
                RegType cmp_re = new RegType(cnt2, RegType.Type.REGISTER,LLVMValueType.COMPARE_RESULT);
                ZextInstr zextInstr = new ZextInstr(cnt2 + 1,LLVMValueType.COMPARE_RESULT,cmp_re,LLVMValueType.INT);
                instructions.add(cmpInstr);
                instructions.add(zextInstr);
            }
            return new RegType(functionCnt.getCnt(), RegType.Type.REGISTER,LLVMValueType.INT);
        }
    }

    private RegType genInstrFromPrimaryExp(PrimaryExp primaryExp,ArrayList<LLVMInstr> instructions) {
        if (primaryExp.getType() == 1) {
            return genInstrFromExp(primaryExp.getExp(),instructions);
        } else if (primaryExp.getType() == 2) { // LVal
            return genInstrFromLval_value(primaryExp.getlVal(),instructions);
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

    private RegType genInstrFromLval_value(LVal lVal,ArrayList<LLVMInstr> instructions) {
        if (lVal.getType() == 1){
            Symbol symbol = manager.findDefinedVar(lVal.getiDent().getTokenValue(),symbolTable);
            LLVMValueType bType = symbol.bType.equals("int") ? LLVMValueType.INT : LLVMValueType.CHAR;
            if (symbol.type == 1){
                return getPointer(lVal.getiDent().getTokenValue(),new RegType(0, RegType.Type.CONST,LLVMValueType.INT),instructions);
            }
            LoadInstr loadInstr;
            int cnt = functionCnt.getCnt();
            if (symbol.tableId == 1){
                loadInstr = new LoadInstr(cnt,bType,bType,lVal.getiDent().getTokenValue());
            } else{
                loadInstr = new LoadInstr(cnt,bType,bType,symbol.reg);

            }
            RegType temp=new RegType(cnt, RegType.Type.REGISTER,bType);
            instructions.add(loadInstr);
            return temp;
        } else{
            Symbol stn = manager.findDefinedVar(lVal.getiDent().getTokenValue(),symbolTable);
            LLVMValueType ty = stn.bType.equals("int") ? LLVMValueType.INT : LLVMValueType.CHAR;
            RegType index = genInstrFromExp(lVal.getExp(),instructions);
            RegType ptr= getPointer(lVal.getiDent().getTokenValue(),index,instructions);
            int cnt = functionCnt.getCnt();
            LoadInstr loadInstr = new LoadInstr (cnt,ty,ty,ptr.number);

            RegType load_reg = new RegType(cnt, RegType.Type.REGISTER,ty);
            instructions.add(loadInstr);
            return load_reg;
        }
    }

    private RegType getPointer(String name, RegType regType,ArrayList<LLVMInstr> instructions) {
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

    private RegType genInstrFromExp(Exp exp,ArrayList<LLVMInstr> instructions) {
        return UniformTy1(genInstrFromAddExp(exp.getAddExp(),instructions),LLVMValueType.INT,instructions);
    }

    private ArrayList<LLVMBasicBlock> buildBasicBlocksFromFor(Stmt stmt) {
        LLVMBasicBlock forStmt1Block = new LLVMBasicBlock("",labelNum++);
        LLVMBasicBlock condBlock = new LLVMBasicBlock("",labelNum++);
        LLVMBasicBlock stmtBlock = new LLVMBasicBlock("",labelNum++);
        LLVMBasicBlock forStmt2Block = new LLVMBasicBlock("",labelNum++);
        LLVMBasicBlock next = new LLVMBasicBlock("",labelNum++);

        int forStmt2 = forStmt2Block.getLabelNum();
        int endFor = next.getLabelNum();

        this.basicBlocks.add(forStmt1Block);
        this.basicBlocks.add(stmtBlock);
        this.basicBlocks.add(forStmt2Block);
        this.basicBlocks.add(next);

        //forStmt1

        ArrayList<LLVMInstr> instructions = new ArrayList<>();
        genInstrFromForStmt(stmt.getF1(),instructions);
        forStmt1Block.addAllInstr(instructions);
        BrInstr brInst = new BrInstr(new RegType(condBlock.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL));
        forStmt1Block.addInstr(brInst);


        //cond
        BrInstr brInst1 = new BrInstr(new RegType(labelNum, RegType.Type.REGISTER,LLVMValueType.LABEL));
        //condBlock.addInstr(brInst1);
        if( stmt.getFor_cond() == null) {
            this.basicBlocks.add(condBlock);
            BrInstr brInstr1 = new BrInstr(new RegType(stmtBlock.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL));
            ArrayList<LLVMInstr> instrs = new ArrayList<>();
            instrs.add(brInstr1);
            condBlock.addAllInstr(instrs);

        } else {
            buildBasicBlockFromCond(stmt.getFor_cond(),stmtBlock,next,condBlock);
        }

        //stmtBlock
        //解析Stmt部分

        brInst1 = new BrInstr(new RegType(labelNum, RegType.Type.REGISTER,LLVMValueType.LABEL));
        stmtBlock.addInstr(brInst1);

        BasicBlockBuilder builder = null;
        Stmt ForStmt = stmt.getFor_stmt();
        if (ForStmt.getType() == 3) {
            builder = new BasicBlockBuilder(funcType,ForStmt.getBlock(),functionCnt);
            builder.setForLabel(forStmt2,endFor);
            this.basicBlocks.addAll(builder.genIrBasicBlock());
        }
        else if (ForStmt.getType() == 4) {
            builder = new BasicBlockBuilder(funcType,ForStmt,functionCnt,2);
            builder.setForLabel(forStmt2,endFor);
            this.basicBlocks.addAll(builder.genIrBasicBlock());
        }
        else if (ForStmt.getType() == 5) {
            //this.basicBlocks.add(stmtBlock);
            builder = new BasicBlockBuilder(funcType,ForStmt,functionCnt,3);
            builder.setForLabel(forStmt2,endFor);
            this.basicBlocks.addAll(builder.genIrBasicBlock());
        }
        else {
            LLVMBasicBlock newBlock = new LLVMBasicBlock("",labelNum++);
            InstrBuilder instructionBuilder = new InstrBuilder(funcType,stmtBlock,new BlockItem(ForStmt),symbolTable,functionCnt);
            instructionBuilder.setForLabel(forStmt2,endFor);
            ArrayList<LLVMInstr> temp = instructionBuilder.genLLVMInstr();
            if (temp != null && !temp.isEmpty()) {
                newBlock.addAllInstr(temp);
            }
            basicBlocks.add(newBlock);
        }

        brInst1 = new BrInstr(new RegType(forStmt2Block.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL));
        basicBlocks.get(basicBlocks.size() - 1).addInstr(brInst1);

        //forStmt2

        ArrayList<LLVMInstr> instructions1 = new ArrayList<>();
        genInstrFromForStmt(stmt.getF2(),instructions1);
        BrInstr brInstr1 = new BrInstr(new RegType(condBlock.getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL));
        instructions1.add(brInstr1);
        forStmt2Block.addAllInstr(instructions1);

        //解析完毕，进入next
        //this.basicBlocks.add(next);
        BrInstr brInstr2 = new BrInstr(new RegType(labelNum, RegType.Type.REGISTER,LLVMValueType.LABEL));
        next.addInstr(brInstr2);
        if (basicBlocks.size() < labelNum) {
            LLVMBasicBlock newBasicBlock = new LLVMBasicBlock("",labelNum++);
            this.basicBlocks.add(newBasicBlock);
        }

        return this.basicBlocks;
    }

    private void setForLabel(int forStmt2, int endFor) {
        this.forCurLabel = forStmt2;
        this.nextLabel = endFor;
    }

    private void genInstrFromForStmt(ForStmt f1, ArrayList<LLVMInstr> instructions) {
        if (f1 == null){
            return;
        }
        LVal lVal = f1.getlVal();
        Symbol stn = manager.findDefinedVar(lVal.getiDent().getTokenValue(),symbolTable);
        LLVMValueType ty = stn.bType.equals("int") ? LLVMValueType.INT : LLVMValueType.CHAR;
        //准备右值
        RegType op2 = genInstrFromExp(f1.getExp(),instructions);
        op2 = UniformTy1(op2,ty,instructions);
        //准备左值并赋值
        if (lVal.getType() == 1){
            if (stn.tableId == 1){
                StoreInstr storeInstr = new StoreInstr(ty,op2,ty,lVal.getiDent().getTokenValue());
                instructions.add(storeInstr);
            } else {
                StoreInstr storeInstr = new StoreInstr(ty,op2,ty,stn.reg);
                instructions.add(storeInstr);
            }
        } else {
            RegType op1 = genInstrFromLval_addr(lVal,instructions);
            StoreInstr storeInstr = new StoreInstr(ty,op2,ty,op1.number);
            instructions.add(storeInstr);
        }
    }

    private RegType genInstrFromLval_addr(LVal lVal,ArrayList<LLVMInstr> instructions) {
        RegType regType = genInstrFromExp(lVal.getExp(),instructions);
        return getPointer(lVal.getiDent().getTokenValue(),regType,instructions);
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


    private ArrayList<RegType> UniformTy(RegType r1, RegType r2,ArrayList<LLVMInstr> instructions) {
        ArrayList<RegType> new_reg = new ArrayList<>();
        if (r1.valueType != LLVMValueType.INT){
            int cnt = functionCnt.getCnt();
            ZextInstr zextInstr = new ZextInstr(cnt,r1.valueType,r1,LLVMValueType.INT);
            new_reg.add(new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.INT));
            instructions.add(zextInstr);
        } else {
            new_reg.add(r1);
        }
        if (r2.valueType != LLVMValueType.INT){
            int cnt = functionCnt.getCnt();
            ZextInstr zextInstr = new ZextInstr(cnt,r2.valueType,r2,LLVMValueType.INT);
            new_reg.add(new RegType(cnt, RegType.Type.REGISTER,LLVMValueType.CHAR));
            instructions.add(zextInstr);
        } else {
            new_reg.add(r2);
        }
        return new_reg;
    }


}
