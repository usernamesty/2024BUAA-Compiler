package LLVM.Type;

public class VarDimType {
    public LLVMValueType valueType;
    public int arraySize;

    public VarDimType(LLVMValueType type,int num) {
        valueType = type;
        arraySize = num;
    }
}
