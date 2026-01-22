package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.instructions.MOV;
// added for ARM
import fr.ensimag.arm.pseudocode.ARMRegister;

public class This extends AbstractExpr {
    
    
    @Override
    public Type verifyExpr3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError{
                if (currentClass == null){
                    throw new ContextualError("La classe n'est pas definie", this.getLocation());
                }
                Type typeClass = currentClass.getType();
                this.setType(typeClass);
                return typeClass;
            }

    @Override
    protected void codeGenExprARM(DecacCompiler compiler, ARMOperand destination) 
    {
        // In ARM calling convention, 'this' is passed in R0, but within a method body, it gets saved to the stack
        Integer thisOffset = compiler.getARMThisOffset();
        
        if (thisOffset != null) 
        {
            if (destination instanceof ARMRegister) 
            {
                ARMRegister destReg = (ARMRegister) destination;
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(destReg, new fr.ensimag.arm.pseudocode.ARMRegisterOffset(thisOffset, ARMRegister.SP)));
            }
        } 
        else 
        {
            if (destination instanceof ARMRegister) 
            {
                ARMRegister destReg = (ARMRegister) destination;
                if (destReg != ARMRegister.R0) 
                {
                    compiler.addARMInstruction(new MOV(destReg, ARMRegister.R0));
                }
            }
        }
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("this");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // No children
    }
}
