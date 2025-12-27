package LLVM.Instruction;

import LLVM.LLVMInstr;
import LLVM.Type.LLVMValueType;
import LLVM.Type.RegType;

import java.util.ArrayList;

public class CallInstr extends LLVMInstr {
    public boolean isVoid;
    public int regNum;
    public String func_name;
    public LLVMValueType returnType;
    public ArrayList<LLVMValueType> paramTypes;
    public ArrayList<RegType> params;

    public CallInstr(boolean isVoid,int regNum,String func_name,LLVMValueType returnType,
                     ArrayList<LLVMValueType> arg_type,ArrayList<RegType> args){
        if (!isVoid){
            this.regNum = regNum;
            this.isVoid = false;
        } else {
            this.isVoid = true;
        }
        this.func_name = func_name;
        this.returnType = returnType;
        this.paramTypes = arg_type;
        this.params = args;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb=new StringBuilder();
        if (!isVoid){
            sb.append("%t").append(regNum).append(" = call ");
        } else {
            sb.append("call ");
        }
        sb.append(returnType.getLLVMValueType()).append(" ");
        sb.append("@");
        sb.append(func_name);
        sb.append("(");
        for (int i = 0;i < paramTypes.size() ; i++){
            LLVMValueType ty = paramTypes.get(i);
            RegType arg = params.get(i);
            sb.append(ty.getLLVMValueType()).append(" ");
            if (arg.type == RegType.Type.REGISTER){
                sb.append("%t");
            }
            sb.append(arg.number);
            if (i != paramTypes.size() - 1){
                sb.append(",");
            }
        }
        sb.append(")");
        sb.append("\n");
        return sb.toString();
    }
}
