package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.arm.pseudocode.instructions.MOV;
import fr.ensimag.arm.pseudocode.instructions.LDR;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;

/**
 * Absence of initialization (e.g. "int x;" as opposed to "int x =
 * 42;").
 *
 * @author gl18
 * @date 01/01/2026
 */
public class NoInitialization extends AbstractInitialization {

    @Override
    protected void verifyInitialization3(DecacCompiler compiler, Type t,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
    }


    /**
     * Node contains no real information, nothing to check.
     */
    @Override
    protected void checkLocation() {
        // nothing
    }

    @Override
    public void decompile(IndentPrintStream s) {
        // nothing
    }

    @Override
    protected void codeGenInit(fr.ensimag.deca.DecacCompiler compiler, GPRegister register, fr.ensimag.deca.context.Type type) {
        // Initialisation par défaut 0 pour int 0.0 pour float
        if (type.isFloat()) {
            compiler.addInstruction(new LOAD(new ImmediateFloat(0.0f), register));
        } else {
            compiler.addInstruction(new LOAD(0, register));
        }
    }

    // added for ARM
    @Override
    protected void codeGenInitARM(fr.ensimag.deca.DecacCompiler compiler, ARMOperand register, fr.ensimag.deca.context.Type type) 
    {
        // Default initialization: 0 for int, 0.0 for float
        if (type.isFloat()) 
        {
            ARMFloatRegister floatReg = (ARMFloatRegister) register;
            // Load 0.0 via register (cannot use immediate float with VMOV)
            ARMRegister tempReg = ARMRegister.getR(2);
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(tempReg, new ARMImmediateInteger(0, true)));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(floatReg, tempReg));
        } else 
        {
            ARMRegister intReg = (ARMRegister) register;
            compiler.addARMInstruction(new MOV(intReg, new ARMImmediateInteger(0)));
        }
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

}
