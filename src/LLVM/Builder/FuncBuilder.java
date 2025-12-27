package LLVM.Builder;

import LLVM.Func.FuncRegCnt;
import LLVM.Func.LLVMFunc;
import LLVM.Func.LLVMFuncFParam;
import LLVM.Type.LLVMValueType;
import frontend.AST.Def.FuncDef;
import frontend.AST.Def.MainFuncDef;
import frontend.AST.FuncFParam;

import java.util.ArrayList;

public class FuncBuilder {
    private int type;
    private FuncDef funcDef;
    private MainFuncDef mainFuncDef;
    private FuncRegCnt functionCnt = new FuncRegCnt(); // 函数变量名计数器
    public FuncBuilder(FuncDef funcDef) {
        this.funcDef = funcDef;
        type = 1;
    }

    public FuncBuilder(MainFuncDef funcDef) {
        this.mainFuncDef = funcDef;
        type = 2;
    }

    public LLVMFunc getNewFunc() {
        LLVMFunc llvmFunc = new LLVMFunc();
        if (type == 1) {
            llvmFunc.setFuncName(funcDef.getFuncName());
            if (funcDef.getFuncType().getFuncType().getTokenValue().equals("int")) {
                llvmFunc.setReType(LLVMValueType.INT);
            } else if (funcDef.getFuncType().getFuncType().getTokenValue().equals("char")) {
                llvmFunc.setReType(LLVMValueType.CHAR);
            } else if (funcDef.getFuncType().getFuncType().getTokenValue().equals("void")) {
                llvmFunc.setReType(LLVMValueType.VOID);
            }
            if (funcDef.getFuncFParams() != null) {
                ArrayList<FuncFParam> fParams = funcDef.getFuncFParams().getfParams();
                ArrayList<LLVMFuncFParam> params = getLlvmFuncFParams(fParams);
                llvmFunc.setParams(params);
                this.functionCnt.addParamCnt(llvmFunc.regNum);// TODO
            }

            BasicBlockBuilder blockBuilder = new BasicBlockBuilder(funcDef.getFuncType().getFuncType().getTokenValue(),funcDef.getBlock(),this.functionCnt);
            llvmFunc.addAllBasicBlock(blockBuilder.getNewBasicBlocks());
            //blockBuilder.AddInstrInBlock1(llvmFunc.store_loadInstrList);
        }
        else {
            llvmFunc.setFuncName("main");
            llvmFunc.setReType(LLVMValueType.INT);
            ArrayList<LLVMFuncFParam> params = new ArrayList<>();
            llvmFunc.setParams(params);
            BasicBlockBuilder blockBuilder = new BasicBlockBuilder("int",mainFuncDef.getBlock(),this.functionCnt);
            llvmFunc.addAllBasicBlock(blockBuilder.getNewBasicBlocks());
        }
        return llvmFunc;
    }

    private static ArrayList<LLVMFuncFParam> getLlvmFuncFParams(ArrayList<FuncFParam> fParams) {
        ArrayList<LLVMFuncFParam> params = new ArrayList<>();
        for (FuncFParam f : fParams) {
            String name = f.getIDent().getTokenValue();
            if (f.getType() == 2 && f.getBType().getTokenValue().equals("int")) {
                LLVMFuncFParam llvmFuncFParam = new LLVMFuncFParam(LLVMValueType.INT,name);
                params.add(llvmFuncFParam);
            } else if (f.getType() == 2 && f.getBType().getTokenValue().equals("char")) {
                LLVMFuncFParam llvmFuncFParam = new LLVMFuncFParam(LLVMValueType.CHAR,name);
                params.add(llvmFuncFParam);
            } else if (f.getType() == 1 && f.getBType().getTokenValue().equals("char")) {
                LLVMFuncFParam llvmFuncFParam = new LLVMFuncFParam(LLVMValueType.CHAR_ARRAY,name);
                params.add(llvmFuncFParam);
            } else if (f.getType() == 1 && f.getBType().getTokenValue().equals("int")) {
                LLVMFuncFParam llvmFuncFParam = new LLVMFuncFParam(LLVMValueType.INT_ARRAY,name);
                params.add(llvmFuncFParam);
            }
        }
        return params;
    }
}
