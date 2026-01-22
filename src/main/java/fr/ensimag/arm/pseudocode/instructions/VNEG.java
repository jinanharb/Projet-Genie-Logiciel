package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

// VNEG (VFP Negate) instruction: Sd = -Sn

public class VNEG extends BinaryInstruction
{
    public VNEG(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    } 
    
    @Override
    public String getName() 
    {
        return "VNEG.F32"; // VFP negate requires .F32 suffix
    } 
}
