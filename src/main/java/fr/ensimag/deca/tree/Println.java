package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.WNL;

/**
 * @author gl18
 * @date 01/01/2026
 */
public class Println extends AbstractPrint {

    /**
     * @param arguments arguments passed to the print(...) statement.
     * @param printHex if true, then float should be displayed as hexadecimal (printlnx)
     */
    public Println(boolean printHex, ListExpr arguments) {
        super(printHex, arguments);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        super.codeGenInst(compiler);
        compiler.addInstruction(new WNL());
    }

    //added for ARM
    protected void codeGenInstARM(DecacCompiler compiler) 
    {
        compiler.usesPrint = true; // Mark that print functions are used
        for (AbstractExpr a : getArguments().getList()) 
        {
            a.codeGenPrintARM(compiler);
        }
        //ajout de l instruction pour le saut de ligne
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BL(new fr.ensimag.arm.pseudocode.Label("print_newline")));
    }

    @Override
    String getSuffix() {
        return "ln";
    }
}
