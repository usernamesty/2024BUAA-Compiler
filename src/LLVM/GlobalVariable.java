package LLVM;

import LLVM.Type.LLVMValueType;

import java.util.ArrayList;

public class GlobalVariable extends LLVMValue{
    private LLVMValueType llvmValueType;

    public enum BType {
        Int,
        Char,
        IntArray,
        CharArray,
        UnInitialed_IntArray,
        printString
    }//int | char | intArray | charArray | intArray_unInitialed
    private BType type;
    private String name;
    private int IntValue;
    private char CharValue;
    private ArrayList<Integer> IntArrayValue = new ArrayList<>();
    private String CharArrayValue = null;
    private int ArraySize = 0;

    public GlobalVariable(LLVMValueType type,String name,BType type1) {
        llvmValueType = type;
        this.name = name;
        this.type = type1;
    }

    public int value_D0;
    public ArrayList<Integer> value_D1;
    public int dim1_size;
    public String stringConst;

    public GlobalVariable(String strName, boolean b, LLVMValueType llvmValueType, String s, int i) {
        type = GlobalVariable.BType.printString;
        this.name = strName;
        this.llvmValueType = llvmValueType;
        stringConst = s;
        this.dim1_size = i;
    }

    public void setIntArrayValue(ArrayList<Integer> intArrayValue) {
        IntArrayValue = intArrayValue;
    }

    public void setCharValue(char charValue) {
        CharValue = charValue;
    }

    public void setIntValue(int intValue) {
        IntValue = intValue;
    }

    public void setCharArrayValue(String charArrayValue) {
        CharArrayValue = charArrayValue;
    }

    public void setArraySize(int arraySize) {
        ArraySize = arraySize;
    }

    @Override
    public String LLVMPrintValue() {
        StringBuilder sb = new StringBuilder();
        if (type != BType.printString) {
            sb.append("@").append(name).append(" =  dso_local global ");
            switch (type) {
                case Int: {
                    sb.append(llvmValueType.getLLVMValueType()).append(" ");
                    sb.append(IntValue).append("\n");
                    break;
                }
                case Char: {
                    sb.append(llvmValueType.getLLVMValueType()).append(" ");
                    sb.append((int)CharValue).append("\n");
                    break;
                }
                case IntArray:
                    sb.append("[").append(ArraySize).append(" x ").append(llvmValueType.getLLVMValueType()).append("]");
                    sb.append(" [");
                    for (int i = 0; i < ArraySize; i++) {
                        if (i < IntArrayValue.size()) {
                            sb.append(llvmValueType.getLLVMValueType()).append(" ").append(IntArrayValue.get(i));
                            if (i != ArraySize - 1) {
                                sb.append(",");
                            }
                        } else {
                            sb.append(llvmValueType.getLLVMValueType()).append(" ").append(0);
                            if (i != ArraySize - 1) {
                                sb.append(",");
                            }
                        }
                    }
                    sb.append("]\n");
                    break;
                case CharArray:
                    sb.append("[").append(ArraySize).append(" x ").append(llvmValueType.getLLVMValueType()).append("] c\"");
                    if (CharArrayValue != null) {
                        for (int i = 1;i <= ArraySize;i++) {
                            if (i < CharArrayValue.length() - 1) {
                                if (i != CharArrayValue.length() - 1 && CharArrayValue.charAt(i) == '\\' && CharArrayValue.charAt(i+1) == 'n'){
                                    sb.append("\\").append("0A");
                                    i++;
                                } else {
                                    sb.append(CharArrayValue.charAt(i));
                                }
                            } else {
                                sb.append("\\").append("00");
                            }
                        }
                    }
                    sb.append("\"\n");
                    break;
                case UnInitialed_IntArray:
                    sb.append("[").append(ArraySize).append(" x ").append(llvmValueType.getLLVMValueType()).append("] ");
                    sb.append("zeroinitializer\n");
                    break;
                default:
            }
        } else {
            sb.append("@").append(name).append("=private unnamed_addr constant [");
            sb.append(calcStringLen()+1);
            sb.append(" x i8] c\"");
            for (int i = 0;i < stringConst.length();i++){
                if (i != stringConst.length() - 1 && stringConst.charAt(i) == '\\' && stringConst.charAt(i+1) == 'n'){
                    sb.append("\\").append("0A");
                    i++;
                } else {
                    sb.append(stringConst.charAt(i));
                }
            }
            sb.append("\\").append("00\", align 1").append("\n");
        }


        return sb.toString();
    }

    public int calcStringLen(){
        int count = 0;
        for (int i = 0;i < stringConst.length();i++){
            if (i != stringConst.length()-1 && stringConst.charAt(i) == '\\'&& stringConst.charAt(i+1)=='n'){
                count++;
                i++;
            }else {
                count++;
            }
        }
        return count;
    }

}
