package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.TernaryInstruction;

//SUB with S suffix: sets condition flags including overflow (V flag)
public class SUBS extends TernaryInstruction
{
    public SUBS(ARMOperand dest, ARMOperand op1, ARMOperand op2)
    {
        super(dest, op1, op2);  
    }
}
