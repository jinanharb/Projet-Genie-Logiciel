package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;

/**
 * Main block of a Deca program.
 *
 * @author gl18
 * @date 01/01/2026
 */
public abstract class AbstractMain extends Tree {

    protected abstract void codeGenMain(DecacCompiler compiler);

    // added for ARM
    protected abstract void codeGenMainARM(DecacCompiler compiler);

    public abstract int getNbVariables();
    /**
     * Implements non-terminal "main" of [SyntaxeContextuelle] in pass 3 
     */
    protected abstract void verifyMain3(DecacCompiler compiler) throws ContextualError;
}
