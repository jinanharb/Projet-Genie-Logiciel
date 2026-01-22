package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class STR extends BinaryInstruction
{
    // ARM STR takes 2 operands, later when we call it we well send registers (which inherits from operand) as parameter
    public STR(ARMOperand src, ARMOperand dest)
    {
        super(src, dest);  
    } 
}