package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;

/**
 * @author gl18
 * @date 01/01/2026
 */
public class Print extends AbstractPrint {
    /**
     * @param arguments arguments passed to the print(...) statement.
     * @param printHex if true, then float should be displayed as hexadecimal (printx)
     */
    public Print(boolean printHex, ListExpr arguments) {
        super(printHex, arguments);
    }

    //added for ARM
    protected void codeGenInstARM(DecacCompiler compiler) 
    {
        for (AbstractExpr a : getArguments().getList()) 
        {
            a.codeGenPrintARM(compiler);
        }
        // No newline for print()
    }

    @Override
    String getSuffix() {
        return "";
    }
}
