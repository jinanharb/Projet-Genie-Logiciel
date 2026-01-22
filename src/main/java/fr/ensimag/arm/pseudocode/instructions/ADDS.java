package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.TernaryInstruction;

// ADD with S suffix: sets condition flags including overflow (V flag which we care about)
public class ADDS extends TernaryInstruction
{
    public ADDS(ARMOperand dest, ARMOperand op1, ARMOperand op2)
    {
        super(dest, op1, op2);  
    }
}
