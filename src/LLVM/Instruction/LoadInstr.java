package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;

public class LoadInstr extends LLVMInstr {
    public int result;
    public LLVMValueType loadType;
    public LLVMValueType ptr;

    public boolean isGlobal;
    public int ptrNum;
    public String ptrName;
    public LoadInstr(int cnt, LLVMValueType bType, LLVMValueType bType1, String tokenValue) {
        this.result = cnt;
        this.loadType = bType;
        this.ptr = bType1;
        this.ptrName = tokenValue;
        this.isGlobal = true;
    }

    public LoadInstr(int cnt, LLVMValueType bType, LLVMValueType bType1, int reg) {
        this.result = cnt;
        this.loadType = bType;
        this.ptr = bType1;
        this.ptrNum = reg;
        this.isGlobal=false;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb=new StringBuilder();
        sb.append("%t").append(result).append(" = load ");
        sb.append(loadType.getLLVMValueType()).append(", ");
        sb.append(ptr.getLLVMValueType()).append("* ");
        if (isGlobal){
            sb.append("@").append(ptrName);
        } else {
            sb.append("%t").append(ptrNum);
        }
        sb.append("\n");
        return sb.toString();
    }
}
