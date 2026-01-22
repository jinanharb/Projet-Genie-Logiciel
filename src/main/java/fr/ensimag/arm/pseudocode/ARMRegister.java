// mirroring IMARegister implementation for ARM architecture

package fr.ensimag.arm.pseudocode;

import java.io.PrintStream;

/**
 * ARM register (R0-R15).
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class ARMRegister extends ARMOperand 
{
    /**
     * ARM registers: R0 to R15
     * R13 = SP (Stack Pointer)
     * R14 = LR (Link Register / return address)
     * R15 = PC (Program Counter)
     */

    private int number;
    
    private ARMRegister(int number) 
    {
        if (number < 0 || number > 15) 
        {
            throw new IllegalArgumentException("ARM register number must be between 0 and 15");
        }
        this.number = number;
    }
    
    public int getNumber() 
    {
        return number;
    }

    public static final ARMRegister R0 = new ARMRegister(0); //scratch register
    public static final ARMRegister R1 = new ARMRegister(1); //scratch register
    public static final ARMRegister R2 = new ARMRegister(2); //scratch register
    public static final ARMRegister R3 = new ARMRegister(3); //scratch register
    public static final ARMRegister R4 = new ARMRegister(4); 
    public static final ARMRegister R5 = new ARMRegister(5);
    public static final ARMRegister R6 = new ARMRegister(6);
    public static final ARMRegister R7 = new ARMRegister(7);
    public static final ARMRegister R8 = new ARMRegister(8);
    public static final ARMRegister R9 = new ARMRegister(9);
    public static final ARMRegister R10 = new ARMRegister(10);
    public static final ARMRegister R11 = new ARMRegister(11);
    public static final ARMRegister R12 = new ARMRegister(12); // scratch register
    public static final ARMRegister R13 = new ARMRegister(13); // SP
    public static final ARMRegister R14 = new ARMRegister(14); // LR
    public static final ARMRegister R15 = new ARMRegister(15); // PC
    
    // Aliases for special registers
    public static final ARMRegister SP = R13;
    public static final ARMRegister LR = R14;
    public static final ARMRegister PC = R15;
    
    //Get register by number (0-15)
    public static ARMRegister getR(int number) 
    {
        switch (number) 
        {
            case 0:  return R0;
            case 1:  return R1;
            case 2:  return R2;
            case 3:  return R3;
            case 4:  return R4;
            case 5:  return R5;
            case 6:  return R6;
            case 7:  return R7;
            case 8:  return R8;
            case 9:  return R9;
            case 10: return R10;
            case 11: return R11;
            case 12: return R12;
            case 13: return R13;
            case 14: return R14;
            case 15: return R15;
            default: throw new IllegalArgumentException("Invalid register number: " + number);
        }
    }
    
    @Override
    public String toString() 
    {
        // special names for special registers
        if (this == R13) return "SP";
        if (this == R14) return "LR";
        if (this == R15) return "PC";

        // general case
        return "R" + number;
    }
}
