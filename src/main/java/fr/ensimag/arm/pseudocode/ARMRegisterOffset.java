package fr.ensimag.arm.pseudocode;

/**
 * 
 * @author gl18
 * @date 01/01/2026
 */

 // ARM Register offset operand for memory addressing [register, #offset] (Example: [SP, #-4] for stack-relative addressing)
public class ARMRegisterOffset extends ARMOperand 
{
    private int offset;
    private ARMRegister register;

    public ARMRegisterOffset(int offset, ARMRegister register) 
    {
        this.offset = offset;
        this.register = register;
    }

    public int getOffset() 
    {
        return offset;
    }

    public ARMRegister getRegister() 
    {
        return register;
    }

    @Override
    public String toString() 
    {
        // ARM syntax: [register, #offset]
        return "[" + register.toString() + ", #" + offset + "]";
    }
}
