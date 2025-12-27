package LLVM;
//Module：整个顶层编译单元，由外部函数声明列表、字符串字面值列表、全局变量列表、函数列表组成

import LLVM.Func.LLVMFunc;

import java.util.ArrayList;

public class LLVMModule {
    private ArrayList<GlobalVariable> globalVariables;
    private ArrayList<LLVMFunc> funcs;

    public LLVMModule() {
        globalVariables = new ArrayList<>();
        funcs = new ArrayList<>();
    }

    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        sb.append("declare i32 @getint()\n" +
                "declare i32 @getchar()\n" +
                "declare void @putint(i32)\n" +
                "declare void @putch(i32)\n" +
                "declare void @putstr(i8*)\n\n");
        for (GlobalVariable variable: globalVariables) {
            sb.append(variable.LLVMPrintValue());
        }

        for (LLVMFunc func : funcs) {
            sb.append("\n");
            sb.append(func.LLVMPrintValue());
        }
        return sb.toString();
    }

    public void addFunc(LLVMFunc func) {
        funcs.add(func);
    }

    public void setGlobalVariables(ArrayList<GlobalVariable> globalVariables) {
        this.globalVariables = globalVariables;
    }

    public void addAllGlobalVariables(ArrayList<GlobalVariable> variables) {
        globalVariables.addAll(variables);
    }
}
