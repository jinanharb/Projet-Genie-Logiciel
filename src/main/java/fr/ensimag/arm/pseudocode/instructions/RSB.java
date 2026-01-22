// Reverse substract

package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.TernaryInstruction;

// RSB (Reverse Subtract) instruction: Rd = op1 - op2, Used for negation: RSB Rd, Rn, #0 => Rd = 0 - Rn

public class RSB extends TernaryInstruction
{
    public RSB(ARMOperand dest, ARMOperand op1, ARMOperand op2)
    {
        super(dest, op1, op2);  
    } 
}
