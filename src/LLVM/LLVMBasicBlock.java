package LLVM;

import LLVM.Func.LLVMFunc;

import java.util.ArrayList;

public class LLVMBasicBlock extends LLVMValue{
    private String name; // 块的名字（label），可能没有
    private ArrayList<LLVMInstr> instructions = new ArrayList<>();
    private LLVMFunc function; // 父function
    private int labelNum;

    public LLVMBasicBlock(String name,int blockCnt) {
        this.name = name;
        this.instructions = new ArrayList<>();
        this.labelNum = blockCnt;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        sb.append("label").append(labelNum).append(":\n");
        for (LLVMInstr instr : instructions) {
            sb.append("\t");
            sb.append(instr.LLVMPrintValue());
        }
        return sb.toString();
    }

    public void addAllInstr(ArrayList<LLVMInstr> temp) {
        instructions.addAll(temp);
    }
    public void addInstr(LLVMInstr instr) { instructions.add(instr); }

    public int getLabelNum() {
        return labelNum;
    }

    public ArrayList<LLVMInstr> getInstructions() {
        return instructions;
    }

    public void setInstructions(ArrayList<LLVMInstr> newInstructions) {
        instructions = newInstructions;
    }

    public void setLabelNum(int labelNum) {
        this.labelNum = labelNum;
    }
}
