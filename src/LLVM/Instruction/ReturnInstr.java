package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;

public class ReturnInstr extends LLVMInstr {
    private LLVMValueType type;
    private RegType regType;

    public ReturnInstr(LLVMValueType llvmValueType, RegType regType) {
        type = llvmValueType;
        this.regType = regType;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb=new StringBuilder();
        if (type == LLVMValueType.VOID){
            return "ret void\n";
        } else {
            sb.append("ret ");
            switch (type){
                case CHAR:
                    sb.append("i8 ");
                    break;
                case INT:
                    sb.append("i32 ");
                    break;
            }
            if (regType.type == RegType.Type.REGISTER){
                sb.append("%t");
            }
            sb.append(regType.number);
        }
        sb.append("\n");
        return sb.toString();
    }
}
