package fr.ensimag.arm.pseudocode.instructions;

import fr.ensimag.arm.pseudocode.Label;
import fr.ensimag.arm.pseudocode.UnaryInstruction;

// BVS  (Branch if V flag is Set <==> overflow occurred)
public class BVS extends UnaryInstruction
{
    public BVS(Label operand)
    {
        super(operand);
    }
}
