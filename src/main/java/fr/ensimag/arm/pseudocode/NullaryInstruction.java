// mirroring Ima NullaryInstruction implementation for ARM architecture

package fr.ensimag.arm.pseudocode;

import java.io.PrintStream;

/**
 * Instruction without operand.
 *
 * @author gl18
 * @date 01/01/2026
 */
public abstract class NullaryInstruction extends Instruction 
{
    @Override
    protected void displayOperands(PrintStream s) 
    {
        // no operand
    }
}
