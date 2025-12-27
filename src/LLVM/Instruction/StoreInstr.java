package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;

public class StoreInstr extends LLVMInstr {

    public LLVMValueType valueType;
    public RegType value;
    public LLVMValueType pointerType;
    public boolean isGlobal;
    public int pointerNum;
    public String pointerName;

    public StoreInstr(LLVMValueType valueType,RegType value,LLVMValueType pointerValue,int num) {
        this.valueType = valueType;
        this.value = value;
        this.pointerType = pointerValue;
        this.pointerNum = num;
        isGlobal = false;
    }

    public StoreInstr(LLVMValueType valueType,RegType value,LLVMValueType pointerValue,String name) {
        this.valueType = valueType;
        this.value = value;
        this.pointerType = pointerValue;
        this.pointerName = name;
        isGlobal = true;
    }
    @Override
    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        sb.append("store ");
        sb.append(valueType.getLLVMValueType()).append(" ");
        if (value.type == RegType.Type.REGISTER){
            sb.append("%t");
        }
        sb.append(value.number).append(", ");
        sb.append(pointerType.getLLVMValueType()).append("* ");
        if (isGlobal){
            sb.append("@").append(pointerName);
        } else {
            sb.append("%t").append(pointerNum);
        }
        sb.append("\n");
        return sb.toString();
    }
}
/*
    store : store <ty> <value>, <ty>* <pointer>
    value : 被存的值
    pointer : 存向的目标
    LLVM IR Store 内存存储指令
 */