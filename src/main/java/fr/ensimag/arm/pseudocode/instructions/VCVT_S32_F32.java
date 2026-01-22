package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

//VCVT.S32.F32: Convert float to signed 32-bit integer
public class VCVT_S32_F32 extends BinaryInstruction
{
    public VCVT_S32_F32(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    } 

    @Override
    public String getName() 
    {
        return "VCVT.S32.F32";
    } 
}
