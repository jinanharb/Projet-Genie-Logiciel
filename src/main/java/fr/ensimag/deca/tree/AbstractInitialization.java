package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;

/**
 * Initialization (of variable, field, ...)
 *
 * @author gl18
 * @date 01/01/2026
 */
public abstract class AbstractInitialization extends Tree {
    
    /**
     * Implements non-terminal "initialization" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     * @param t corresponds to the "type" attribute
     * @param localEnv corresponds to the "env_exp" attribute
     * @param currentClass 
     *          corresponds to the "class" attribute (null in the main bloc).
     */
    protected abstract void verifyInitialization3(DecacCompiler compiler,
            Type t, EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError;

    /**
     * Génération du code lié à l'initialisation.
     */
    protected abstract void codeGenInit(DecacCompiler compiler, GPRegister register, fr.ensimag.deca.context.Type type);

    // added for ARM
    protected abstract void codeGenInitARM(DecacCompiler compiler, fr.ensimag.arm.pseudocode.ARMOperand register, fr.ensimag.deca.context.Type type);

}
