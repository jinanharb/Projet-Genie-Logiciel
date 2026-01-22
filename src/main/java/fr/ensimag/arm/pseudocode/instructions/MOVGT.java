package fr.ensimag.arm.pseudocode.instructions;

import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class MOVGT extends BinaryInstruction 
{
    public MOVGT(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    }
    
    @Override
    public String getName() 
    {
        return "MOVGT";  
    }
}