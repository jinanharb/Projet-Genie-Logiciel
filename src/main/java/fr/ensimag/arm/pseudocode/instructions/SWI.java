package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.UnaryInstruction;

//SWI (Software Interrupt) instruction for syscalls
public class SWI extends UnaryInstruction
{
    public SWI(ARMOperand op1)
    {
        super(op1);  
    } 
}
