package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;

public class AllocaInstr extends LLVMInstr {
    //alloca : <result> = alloca <type>
    private int regNum;
    private LLVMValueType type;
    private int arraySize;

    public AllocaInstr(int num,LLVMValueType type) {
        regNum = num;
        this.type = type;
    }

    public AllocaInstr(int num,LLVMValueType type,int size) {
        regNum = num;
        this.type = type;
        this.arraySize = size;
    }
    @Override
    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        sb.append("%t").append(regNum).append(" = alloca ");
        if (type == LLVMValueType.CHAR || type == LLVMValueType.INT) {
            sb.append(type.getLLVMValueType()).append("\n");
        } else if (type == LLVMValueType.INT_ARRAY){
            sb.append("[ ").append(arraySize).append(" x i32 ]\n");
        } else if (type == LLVMValueType.CHAR_ARRAY) {
            sb.append("[ ").append(arraySize).append(" x i8 ]\n");
        }
        return sb.toString();
    }
}
