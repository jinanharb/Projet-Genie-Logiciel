// mirroring IMAOperand implementation for ARM architecture

package fr.ensimag.arm.pseudocode;

import java.io.PrintStream;

/**
 * Base class for ARM operands (registers, immediates, etc.)
 * 
 * @author gl18
 * @date 01/01/2026
 */
public abstract class ARMOperand 
{
    @Override
    public abstract String toString();
}
