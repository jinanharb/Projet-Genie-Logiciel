/**
 * Utilities used for ARM code generation. (adapted from IMA)
 *
 * The code generation itself is implement as methods of the {@link fr.ensimag.deca.tree.Tree}
 * class.
 *
 * @author gl18
 * @date 01/01/2026
 */
package fr.ensimag.deca.codegen;


// for ARM, we're reserving R0, R1, R2, R3 and R12 as scratch registers, R4 to R11 for general use, and we already used R13 (SP), R14 (LR), R15 (PC)
// respecting the AAPCS convention

import fr.ensimag.arm.pseudocode.ARMRegister;

public class ARMRegisterController 
{
    private int currentRegister = 4; 
    private int maxRegister = 11; // R4 to R11 are available for allocation
    private int maxUsed = 3; // highest register allocated so far (R4-11), 3 means none yet

    public ARMRegisterController(int max) 
    {
        // R13, R14, R15 are reserved, never allocate
        this.maxRegister = Math.min(max, 11); 
    }

    public ARMRegister getFreeRegister() 
    {
        // Logique pour retourner R3, puis R4, etc.
        if (currentRegister <= maxRegister) 
        {
            ARMRegister reg = ARMRegister.getR(currentRegister);
            maxUsed = Math.max(maxUsed, currentRegister);
            currentRegister++;
            return reg;
        }
        return null;
    }

    public void releaseRegister() 
    {
        if (currentRegister > 4) 
        {
            currentRegister--;
        }
    }

    public int getMaxUsedRegister() 
    {
        return maxUsed;
    }
}


