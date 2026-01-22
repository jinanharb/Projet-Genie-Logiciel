package fr.ensimag.arm.pseudocode.instructions;

import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

public class VCMP extends BinaryInstruction
{
    public VCMP(ARMOperand op1, ARMOperand op2)
    {
        super(op1, op2);  
    }
    
    @Override
    public String getName()
    {
        return "VCMP.F32";
    }
}