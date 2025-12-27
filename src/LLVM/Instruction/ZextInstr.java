package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;

public class ZextInstr extends LLVMInstr {
    public int result;
    public LLVMValueType originTy;
    public RegType value;
    public LLVMValueType targetTy;
    public ZextInstr(int cnt1, LLVMValueType valueType, RegType temp, LLVMValueType llvmValueType) {
        result = cnt1;
        originTy = valueType;
        value = temp;
        targetTy = llvmValueType;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        sb.append("%t").append(result).append(" = zext ");
        sb.append(originTy.getLLVMValueType()).append(" ");
        if (value.type == RegType.Type.REGISTER){
            sb.append("%t");
        }
        sb.append(value.number).append(" to ");
        sb.append(targetTy.getLLVMValueType()).append("\n");
        return sb.toString();
    }
}
