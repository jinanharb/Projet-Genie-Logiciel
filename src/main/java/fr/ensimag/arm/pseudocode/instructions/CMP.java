package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class CMP extends BinaryInstruction
{
    // ARM CMP takes 2 operands, later when we call it we well send registers (which inherit from operand) as parameters
    public CMP(ARMOperand op1, ARMOperand op2)
    {
        super(op1, op2);  
    } 
}