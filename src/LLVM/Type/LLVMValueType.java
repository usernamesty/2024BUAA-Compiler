package LLVM.Type;

public enum LLVMValueType {
    GLOBAL_INT("global i32 "),
    GLOBAL_CHAR("global i8"),
    VOID("void"),
    INT("i32"),
    CHAR("i8"),
    INT_ARRAY("i32*"),
    CHAR_ARRAY("i8*"),
    COMPARE_RESULT("i1"),
    LABEL("label");
    private final String LLVMValueType;
    LLVMValueType(String a) {
        LLVMValueType = a;
    }

    public String getLLVMValueType() {
        return LLVMValueType;
    }

}
