package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

//VCVT.F32.S32:Convert signed 32-bit integer to float
public class VCVT_F32_S32 extends BinaryInstruction
{
    public VCVT_F32_S32(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    } 

    @Override
    public String getName() 
    {
        return "VCVT.F32.S32";
    } 
}
