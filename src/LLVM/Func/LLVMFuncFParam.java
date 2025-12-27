package LLVM.Func;

import LLVM.LLVMValue;
import LLVM.Type.LLVMValueType;

public class LLVMFuncFParam extends LLVMValue {
    public String paramName;

    public LLVMValueType valueType;

    public LLVMFuncFParam(LLVMValueType valueType,String name) {
        this.valueType = valueType;
        this.paramName = name;
    }

    @Override
    public String LLVMPrintValue() {
        return valueType.getLLVMValueType();
    }

}
