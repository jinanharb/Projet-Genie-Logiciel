package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class VSTR extends BinaryInstruction
{
    public VSTR(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    } 

    @Override
    public String getName() 
    {
        return "VSTR.F32"; // Arm requires the .F32 suffix for float storing
    } 
}