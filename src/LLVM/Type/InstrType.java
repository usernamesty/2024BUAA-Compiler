package LLVM.Type;

public enum InstrType {
    /* Binary */

    /* Arithmetic Binary */
    Add, // +
    Sub,// -
    Mul,// *
    Div,// /
    Mod,// %

    /* Logic Binary */
    Lt, // <
    Le, // <=
    Ge, // >=
    Gt, // >
    Eq, // ==
    Ne, // !=
    And,// &
    Or, // |

    /* Terminator */
    Br,
    Call,
    Ret,

    /* mem op */
    Alloca,
    Load,
    Store,
    GEP, // Get Element Ptr
    Zext,
    Phi,//用于 mem2reg
}
