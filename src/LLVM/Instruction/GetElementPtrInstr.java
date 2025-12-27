package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;
import LLVM.Type.VarDimType;

public class GetElementPtrInstr extends LLVMInstr {
    public GetElementPtrInstr(int cnt, VarDimType varDimType, String name, RegType regType) {
        gepType = GEPType.GLOBAL;
        this.regNum = cnt;
        this.type = varDimType;
        this.regType = regType;
        this.isGlobal=true;
        this.name=name;
    }

    public GetElementPtrInstr(int cnt, VarDimType varDimType, int reg, RegType regType) {
        gepType = GEPType.NORMAL;
        this.regNum = cnt;
        this.type = varDimType;
        this.regType = regType;
        this.isGlobal = false;
        this.ptrNum = reg;
    }

    public GetElementPtrInstr(int cnt, LLVMValueType valueType, int reg, RegType regType) {
        gepType = GEPType.FUNC_R_PARAM;
        this.regNum = cnt;
        this.funcPtrType = valueType;
        this.regType = regType;
        this.ptrNum = reg;
    }

    //    <result> = getelementptr <ty>, <ty>* <ptrval>{, [inrange] <ty> <idx>}*
//    %3 = getelementptr i32, i32* @a, i32 3
    public enum GEPType{
        GLOBAL,
        NORMAL,
        FUNC_R_PARAM;
    }
    public int regNum;
    public VarDimType type;
    public int ptrNum;
    public boolean isGlobal;
    public GEPType gepType;
    public String name;
    public RegType regType;
    public LLVMValueType funcPtrType;

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        sb.append("%t").append(regNum).append(" = getelementptr ");
        if (gepType == GEPType.FUNC_R_PARAM) {
            if (funcPtrType == LLVMValueType.CHAR){
                    sb.append("i8, i8* ");
            } else if (funcPtrType == LLVMValueType.INT) {
                sb.append("i32, i32* ");
            }
            sb.append("%t");
            sb.append(ptrNum).append(", i32 ");
            if (regType.type == RegType.Type.CONST){
                sb.append(regType.number);
            } else {
                sb.append("%t");
                sb.append(regType.number);
            }
            sb.append("\n");
            return sb.toString();
        }
        sb.append("[").append(type.arraySize).append(" x ");
        sb.append(type.valueType.getLLVMValueType());
        sb.append("], ").append("[").append(type.arraySize).append(" x ");
        sb.append(type.valueType.getLLVMValueType());
        sb.append("]* ");
        if (isGlobal) {
            sb.append("@").append(name).append(",");
        } else {
            sb.append("%t").append(ptrNum).append(", ");
        }
        sb.append("i32 0, i32 ");
        if (regType.type == RegType.Type.CONST){
            sb.append(regType.number);
        } else {
            sb.append("%t").append(regType.number);
        }
        sb.append("\n");
        return sb.toString();
    }
}
