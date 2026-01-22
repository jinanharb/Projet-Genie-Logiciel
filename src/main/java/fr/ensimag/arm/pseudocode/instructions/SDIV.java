package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.TernaryInstruction;

public class SDIV extends TernaryInstruction
{
    // ARM SDIV (signed divide) takes 3 operands, later when we call it we well send registers (which inherits from operand) as parameter
    public SDIV(ARMOperand dest, ARMOperand op1, ARMOperand op2)
    {
        super(dest, op1, op2);  
    } 
}