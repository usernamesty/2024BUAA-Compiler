package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;

public class CmpInstr extends LLVMInstr {

    public int result;
    public enum Cmp_Cond{
        EQ,
        NEQ,
        SGT,
        SGE,
        SLT,
        SLE
    }
    public Cmp_Cond cond;
    public LLVMValueType ty;
    public RegType reg1;
    public RegType reg2;

    public CmpInstr(int cnt, Cmp_Cond cmpCond, LLVMValueType llvmValueType, RegType reg1, RegType zero) {
        this.result = cnt;
        this.ty = llvmValueType;
        this.cond = cmpCond;
        this.reg1 = reg1;
        this.reg2 = zero;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb=new StringBuilder();
        sb.append("%t").append(result).append(" = icmp ");
        switch (cond){
            case EQ:
                sb.append("eq ");
                break;
            case NEQ:
                sb.append("ne ");
                break;
            case SGT:
                sb.append("sgt ");
                break;
            case SGE:
                sb.append("sge ");
                break;
            case SLT:
                sb.append("slt ");
                break;
            case SLE:
                sb.append("sle ");
                break;
        }
        sb.append(ty.getLLVMValueType()).append(" ");
        if (reg1.type == RegType.Type.CONST){
            sb.append(reg1.number);
        } else {
            sb.append("%t").append(reg1.number);
        }
        sb.append(", ");
        if (reg2.type == RegType.Type.CONST){
            sb.append(reg2.number);
        } else {
            sb.append("%t").append(reg2.number);
        }
        sb.append("\n");
        return sb.toString();
    }
}
