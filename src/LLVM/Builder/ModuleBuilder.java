package LLVM.Builder;

import LLVM.GlobalVariable;
import LLVM.Func.LLVMFunc;
import LLVM.LLVMModule;
import frontend.AST.CompUnit;
import frontend.AST.Def.FuncDef;
import frontend.AST.Def.MainFuncDef;

import java.util.ArrayList;

import static LLVM.LLVMController.controller;

public class ModuleBuilder {
    private CompUnit compUnit; // 语法树的全部信息
    private LLVMModule module; // 顶层Module单元

    public ModuleBuilder(CompUnit compUnit) {
        this.compUnit = compUnit;
    }

    public LLVMModule getNewModule() {
        ArrayList<GlobalVariable> variables =  controller.setGlobalVariable(compUnit);
        module = new LLVMModule();
        if (variables != null) {
            this.module.setGlobalVariables(variables);
        } else {
            this.module.setGlobalVariables(new ArrayList<>());
        }

        ArrayList<FuncDef> funcDefList = compUnit.getFuncDefs();
        for (FuncDef def : funcDefList) {
            FuncBuilder funcBuilder = new FuncBuilder(def);
            LLVMFunc func = funcBuilder.getNewFunc();
            module.addFunc(func);
        }

        MainFuncDef mainFuncDef = compUnit.getMainFuncDef();
        FuncBuilder funcBuilder = new FuncBuilder(mainFuncDef);
        LLVMFunc func = funcBuilder.getNewFunc();
        module.addFunc(func);
        module.addAllGlobalVariables(controller.getPutString());
        return this.module;
    }
}
