package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class LDR extends BinaryInstruction
{
    // ARM LDR takes 2 operands, later when we call it we well send registers (which inherits from operand) as parameter
    public LDR(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    } 
}