package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.UnaryInstruction;

public class POP extends UnaryInstruction
{
    // ARM POP takes 1 operand, later when we call it we well send registers (which inherits from operand) as parameter
    public POP(ARMOperand op1)
    {
        super(op1);  
    }
    
    @Override
    protected void displayOperands(PrintStream s) {
        s.print(" {");
        s.print(getOperand());
        s.print("}");
    }
}