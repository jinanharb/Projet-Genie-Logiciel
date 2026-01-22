// mirroring ima ImmediateInteger implementation for ARM architecture

package fr.ensimag.arm.pseudocode;

/**
 * Immediate operand representing an integer.
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class ARMImmediateInteger extends ARMOperand 
{
    private int value;
    private boolean useLiteralPool;

    public ARMImmediateInteger(int value) 
    {
        super();
        this.value = value;
        this.useLiteralPool = false;
    }

    public ARMImmediateInteger(int value, boolean useLiteralPool) 
    {
        super();
        this.value = value;
        this.useLiteralPool = useLiteralPool;
    }

    @Override
    public String toString() 
    {
        if (useLiteralPool) \
        {
            return String.format("=0x%08X", value);
        }
        return "#" + value;
    }
}
