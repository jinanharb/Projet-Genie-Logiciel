package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;

//VCVT.F64.F32: Convert single-precision float to double-precision float
public class VCVT_F64_F32 extends BinaryInstruction
{
    public VCVT_F64_F32(ARMOperand dest, ARMOperand src)
    {
        super(dest, src);  
    } 

    @Override
    public String getName() 
    {
        return "VCVT.F64.F32";
    } 
}
