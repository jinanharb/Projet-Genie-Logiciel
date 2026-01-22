// mirroring Ima UnaryInstruction implementation for ARM architecture


package fr.ensimag.arm.pseudocode;

import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * Instruction with a single operand.
 *
 * @author gl18
 * 
 * @date 01/01/2026
 */
public abstract class UnaryInstruction extends Instruction 
{
    private ARMOperand operand;

    @Override
    protected void displayOperands(PrintStream s) 
    {
        s.print(" ");
        s.print(operand);
    }

    protected UnaryInstruction(ARMOperand operand) 
    {
        Validate.notNull(operand);
        this.operand = operand;
    }

    public ARMOperand getOperand() 
    {
        return operand;
    }

}
