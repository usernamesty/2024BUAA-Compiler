package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;

public class CalcInstr extends LLVMInstr {
    public enum CalcType {
        ADD,
        SUB,
        MUL,
        SDIV,
        SREM;
    }

    public int curRegNum;
    public CalcType calcType;
    public LLVMValueType type;
    public RegType reg1, reg2;

    public CalcInstr(int result, CalcType tp1, LLVMValueType type, RegType op1, RegType op2) {
        this.curRegNum = result;
        this.calcType = tp1;
        this.type = type;
        this.reg1 = op1;
        this.reg2 = op2;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        sb.append("%t").append(curRegNum).append(" = ");
        switch (calcType) {
            case ADD:
                sb.append("add ");
                break;
            case SUB:
                sb.append("sub ");
                break;
            case MUL:
                sb.append("mul ");
                break;
            case SDIV:
                sb.append("sdiv ");
                break;
            case SREM:
                sb.append("srem ");
                break;
        }
        switch (type) {
            case CHAR:
                sb.append("i8 ");
                break;
            case INT:
                sb.append("i32 ");
                break;
        }
        switch (reg1.type) {
            case REGISTER:
                sb.append("%t").append(reg1.number);
                break;
            case CONST:
                sb.append(reg1.number);
                break;
        }
        sb.append(", ");
        switch (reg2.type) {
            case REGISTER:
                sb.append("%t").append(reg2.number);
                break;
            case CONST:
                sb.append(reg2.number);
                break;
        }
        sb.append("\n");
        return sb.toString();

    }
}
