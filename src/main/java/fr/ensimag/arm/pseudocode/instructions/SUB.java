package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.TernaryInstruction;

public class SUB extends TernaryInstruction
{
    // ARM SUB takes 3 operands, later when we call it we well send registers (which inherit from operand) as parameters
    public SUB(ARMOperand dest, ARMOperand op1, ARMOperand op2)
    {
        super(dest, op1, op2);  
    } 
}