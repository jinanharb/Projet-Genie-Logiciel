// added for float immediate values

package fr.ensimag.arm.pseudocode;

/**
 * Immediate operand representing a float.
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class ARMImmediateFloat extends ARMOperand {
    private float value;

    public ARMImmediateFloat(float value) 
    {
        super();
        this.value = value;
    }

    @Override
    public String toString() {
        return "=" + value;  // Use literal pool syntax =value instead of immediate #value
    }
}
