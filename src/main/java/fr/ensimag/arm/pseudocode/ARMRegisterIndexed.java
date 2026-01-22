package fr.ensimag.arm.pseudocode;

/**
 * 
 * @author gl18
 * @date 01/01/2026
 */

// ARM Register indexed operand for memory addressing [base, index]
public class ARMRegisterIndexed extends ARMOperand 
{
    private ARMRegister base;
    private ARMRegister index;

    public ARMRegisterIndexed(ARMRegister base, ARMRegister index) 
    {
        this.base = base;
        this.index = index;
    }

    public ARMRegister getBase() 
    {
        return base;
    }

    public ARMRegister getIndex() 
    {
        return index;
    }

    @Override
    public String toString() 
    {
        // ARM syntax: [base, index]
        return "[" + base.toString() + ", " + index.toString() + "]";
    }
}
