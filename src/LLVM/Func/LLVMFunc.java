package LLVM.Func;

import LLVM.Instruction.AllocaInstr;
import LLVM.Instruction.BrInstr;
import LLVM.Instruction.ReturnInstr;
import LLVM.Instruction.StoreInstr;
import LLVM.LLVMBasicBlock;
import LLVM.LLVMInstr;
import LLVM.LLVMValue;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;
import frontend.Symbol;
import frontend.SymbolTable;

import java.util.ArrayList;

import static LLVM.Builder.BlockCnt.blockCnt;
import static LLVM.Builder.BlockCnt.labelNum;
import static frontend.SymbolManager.manager;

public class LLVMFunc extends LLVMValue {
    private String FuncName;
    private LLVMValueType reType;
    private ArrayList<LLVMFuncFParam> params = new ArrayList<>();
    private ArrayList<LLVMBasicBlock> items = new ArrayList<>();
    private SymbolTable curTable;
    public int regNum;

    public LLVMFunc() {
        curTable = manager.getSymbolTable(blockCnt + 1);
    }

    public void setFuncName(String funcName) {
        FuncName = funcName;
    }

    public void setReType(LLVMValueType reType) {
        this.reType = reType;
    }

    public void setParams(ArrayList<LLVMFuncFParam> params) {
        this.params = params;
        AddTable_items();
    }

    private void AddTable_items() {
        int size = params.size();
        int paramNum = 0;
        for (int i = 0 ; i < size; i++){
            if (params.get(i).valueType == LLVMValueType.CHAR_ARRAY || params.get(i).valueType == LLVMValueType.INT_ARRAY){
                curTable.getDefinedVar(params.get(i).paramName).reg = i;
                curTable.getDefinedVar(params.get(i).paramName).isValid = true;
            } else {
                curTable.getDefinedVar(params.get(i).paramName).reg = paramNum + size;
                curTable.getDefinedVar(params.get(i).paramName).isValid = true;
                paramNum++;
            }
        }
        //准备初始化指令
        int i = 0;
        for (LLVMFuncFParam ty1 : params){
            LLVMValueType ty = ty1.valueType;
            if (!(params.get(i).valueType == LLVMValueType.CHAR_ARRAY || params.get(i).valueType == LLVMValueType.INT_ARRAY)){
                store_loadInstrList.add(new AllocaInstr(size,ty));
                store_loadInstrList.add(new StoreInstr(ty,new RegType(i, RegType.Type.REGISTER,ty),ty,size));
                size++;
                i++;
            } else {
                i++;
            }
        }
        regNum = size ;
    }

    public ArrayList<LLVMInstr> store_loadInstrList = new ArrayList<>();

    @Override
    public String LLVMPrintValue() {
        if (reType == LLVMValueType.VOID) {
            ReturnInstr returnInstr = new ReturnInstr(LLVMValueType.VOID, new RegType(0, RegType.Type.CONST, LLVMValueType.INT));
            if (items.isEmpty()) {
                LLVMBasicBlock newblock = new LLVMBasicBlock("",labelNum++);
                newblock.addInstr(returnInstr);
                items.add(newblock);
            } else {
                ArrayList<LLVMInstr> instrs = items.get(items.size() - 1).getInstructions();
                instrs.add(returnInstr);
            }
        }
        clearUnReachableInstr();
        addBrInst();
        StringBuilder sb = new StringBuilder();
        sb.append("define dso_local ");
        sb.append(reType.getLLVMValueType()).append(" @");
        sb.append(FuncName).append("(");
        for (int i = 0; i < params.size(); i++) {
            sb.append(params.get(i).LLVMPrintValue());
            sb.append(" %t").append(i);
            if (i != params.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append(") {\n");
        for (LLVMInstr instr : store_loadInstrList) {
            sb.append("\t");
            sb.append(instr.LLVMPrintValue());
        }
        if (!items.isEmpty()) {
            BrInstr brInstr = new BrInstr(new RegType(items.get(0).getLabelNum(), RegType.Type.REGISTER, LLVMValueType.LABEL));
            sb.append("\t").append(brInstr.LLVMPrintValue());
        }
        for (LLVMBasicBlock item : items) {
            sb.append(item.LLVMPrintValue());
        }

        sb.append("}\n");
        return sb.toString();
    }


    public void addAllBasicBlock(ArrayList<LLVMBasicBlock> newBasicBlocks) {
        items.addAll(newBasicBlocks);
    }
    public void addBrInst(){
        for (int i = 0;i < items.size() - 1 ;i++){
            int size = items.get(i).getInstructions().size();
            if (size == 0){
                BrInstr brInstr = new BrInstr(new RegType(items.get(i+1).getLabelNum(), RegType.Type.REGISTER,LLVMValueType.LABEL));
                items.get(i).getInstructions().add(brInstr);
                continue;
            }

                ArrayList<LLVMInstr> list = items.get(i).getInstructions();
                boolean judge = list.get(size - 1) instanceof BrInstr || list.get(size - 1) instanceof ReturnInstr;
                if (!judge) {
                    BrInstr brInstr = new BrInstr(new RegType(items.get(i + 1).getLabelNum(), RegType.Type.REGISTER, LLVMValueType.LABEL));
                    list.add(brInstr);
                }

        }
    }
    public void clearUnReachableInstr(){
        for (LLVMBasicBlock basicBlock : items){
            ArrayList<LLVMInstr> instructions = basicBlock.getInstructions();
            ArrayList<LLVMInstr> new_instructions = new ArrayList<>();
            for (LLVMInstr instruction :instructions){
                if (instruction instanceof BrInstr || instruction instanceof ReturnInstr){
                    new_instructions.add(instruction);
                    break;
                } else {
                    new_instructions.add(instruction);
                }
            }
            basicBlock.setInstructions(new_instructions);
        }
    }
}
