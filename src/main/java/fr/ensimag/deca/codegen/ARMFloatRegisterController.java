/**
 * Utilities used for ARM code generation. (added for float registers)
 *
 *
 * @author gl18
 * @date 01/01/2026
 */
package fr.ensimag.deca.codegen;

// for ARM float registers, all of them are general purpose (S0 to S31)

import fr.ensimag.arm.pseudocode.ARMFloatRegister;

public class ARMFloatRegisterController 
{
    private int maxRegister = 31; 
    private int maxUsed = -1; // -1 means none used yet
    private boolean[] inUse;  // Track which registers are live

    public ARMFloatRegisterController(int max) 
    {
        this.maxRegister = Math.min(max, 31);
        this.inUse = new boolean[32];  
    }

    public ARMFloatRegister getFreeRegister() 
    {
        for (int i = 0; i <= maxRegister; i++) 
        {
            if (!inUse[i]) 
            {
                inUse[i] = true;
                maxUsed = Math.max(maxUsed, i);
                return ARMFloatRegister.getS(i);
            }
        }
        return null; 
    }

    public void releaseRegister(ARMFloatRegister reg) 
    {
        if (reg != null) 
        {
            int num = reg.getNumber();
            if (num >= 0 && num <= maxRegister) 
            {
                inUse[num] = false;
            }
        }
    }
    
    public void markAsUsed(ARMFloatRegister reg) 
    {
        if (reg != null) 
        {
            int num = reg.getNumber();
            if (num >= 0 && num <= maxRegister) 
            {
                inUse[num] = true;
                maxUsed = Math.max(maxUsed, num);
            }
        }
    }

    public int getMaxUsedRegister() 
    {
        return maxUsed;
    }
}