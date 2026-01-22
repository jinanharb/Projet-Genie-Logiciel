package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class MOV extends BinaryInstruction
{
    // ARM MOV takes 2 operands, later when we call it we well send registers (which inherit from operand) as parameters
    public MOV(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    } 
}