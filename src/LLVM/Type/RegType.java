package LLVM.Type;

public class RegType {
    public enum Type {
        CONST,
        REGISTER;
    }
    //上述三种类型无论哪种都是number
    //比如 i32 1  i8 1   i32 %1
    public int number;
    public Type type;
    public LLVMValueType valueType;
    public RegType (int number,Type type,LLVMValueType ty) {
        this.type = type;
        this.number = number;
        this.valueType = ty;
    }
}
