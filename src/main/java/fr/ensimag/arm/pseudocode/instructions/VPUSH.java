package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.Instruction;
import org.apache.commons.lang.Validate;

// VPUSH - Push VFP registers onto stack
public class VPUSH extends Instruction
{
    private ARMOperand register;
    
    public VPUSH(ARMOperand register)
    {
        Validate.notNull(register);
        this.register = register;
    }

    @Override
    public String getName() 
    {
        return "VPUSH";
    }
    
    @Override
    protected void displayOperands(PrintStream s) 
    {
        s.print(" {");
        s.print(register);
        s.print("}");
    }
}
