package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.RegType;

public class BrInstr extends LLVMInstr {
    public int type;
    public RegType cond;
    public RegType labelIfStmt;
    public RegType labelElseStmt;

    public BrInstr(RegType regType) {
        type = 1;
        this.labelIfStmt = regType;
    }

    public BrInstr(RegType opCompare, RegType labelIfStmt, RegType labelElseStmt) {
        this.cond = opCompare;
        this.labelIfStmt = labelIfStmt;
        this.labelElseStmt = labelElseStmt;
        type = 2;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb=new StringBuilder();
        if (type == 2){
            sb.append("br i1 ");
            if (cond.type == RegType.Type.REGISTER){
                sb.append("%t");
            }
            sb.append(cond.number).append(", label ");
            if (labelIfStmt.type == RegType.Type.REGISTER){
                sb.append("%label");
            }
            sb.append(labelIfStmt.number).append(", label ");
            if (labelElseStmt.type== RegType.Type.REGISTER){
                sb.append("%");
            }
            sb.append("label").append(labelElseStmt.number).append("\n");
            return sb.toString();
        } else {
            sb.append("br label ");
            if (labelIfStmt.type == RegType.Type.REGISTER){
                sb.append("%");
            }
            sb.append("label").append(labelIfStmt.number).append("\n");
            return sb.toString();
        }
    }
}
