package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;

public class TruncInstr extends LLVMInstr {
    public int result;
    public LLVMValueType originTy;
    public RegType value;
    public LLVMValueType targetTy;
    public TruncInstr(int cnt, LLVMValueType llvmValueType, RegType re, LLVMValueType llvmValueType1) {
        this.result = cnt;
        this.originTy = llvmValueType;
        this.value = re;
        this.targetTy = llvmValueType1;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb=new StringBuilder();
        sb.append("%t").append(result).append(" = trunc ");
        sb.append(originTy.getLLVMValueType()).append(" ");
        if (value.type == RegType.Type.REGISTER){
            sb.append("%t");
        }
        sb.append(value.number).append(" to ");
        sb.append(targetTy.getLLVMValueType()).append("\n");
        return sb.toString();
    }
}
