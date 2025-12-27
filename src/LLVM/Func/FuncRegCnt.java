package LLVM.Func;

public class FuncRegCnt {
    private int cnt = 0;

    public FuncRegCnt() {

    }

    public int getCnt() {
        int ret = cnt;
        cnt += 1;
        return ret;
    }

    public void addParamCnt(int paramSize) {
        cnt += paramSize;
    }
}
