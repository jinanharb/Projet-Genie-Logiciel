package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.UnaryInstruction;

public class PUSH extends UnaryInstruction
{
    // ARM PUSH takes 1 operand, later when we call it we well send registers (which inherits from operand) as parameter
    public PUSH(ARMOperand op1)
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