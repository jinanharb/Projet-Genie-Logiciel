package fr.ensimag.arm.pseudocode.instructions;

import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class MOVEQ extends BinaryInstruction 
{
    public MOVEQ(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    }
    
    @Override
    public String getName() 
    {
        return "MOVEQ";  
    }
}