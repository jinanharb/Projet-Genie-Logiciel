// Float registers: S0 to S31 are separate

package fr.ensimag.arm.pseudocode;

import java.io.PrintStream;

/**
 * ARM float registers (S0-S31 for single precision, D0-D15 for double precision).
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class ARMFloatRegister extends ARMOperand 
{
    /**
     * ARM float registers: S0 to S31 (single precision)
     * ARM double registers: D0 to D15 (double precision, added for print) 
     */

    private int number;
    private boolean isDouble; // true for D registers, false for S registers
    
    private ARMFloatRegister(int number, boolean isDouble) 
    {
        if (isDouble) {
            if (number < 0 || number > 15) 
            {
                throw new IllegalArgumentException("ARM double register number must be between 0 and 15");
            }
        } else {
            if (number < 0 || number > 31) 
            {
                throw new IllegalArgumentException("ARM float register number must be between 0 and 31");
            }
        }
        this.number = number;
        this.isDouble = isDouble;
    }
    
    public int getNumber() 
    {
        return number;
    }
    
    public boolean isDouble() 
    {
        return isDouble;
    }

    public static final ARMFloatRegister S0 = new ARMFloatRegister(0, false); 
    public static final ARMFloatRegister S1 = new ARMFloatRegister(1, false); 
    public static final ARMFloatRegister S2 = new ARMFloatRegister(2, false); 
    public static final ARMFloatRegister S3 = new ARMFloatRegister(3, false); 
    public static final ARMFloatRegister S4 = new ARMFloatRegister(4, false); 
    public static final ARMFloatRegister S5 = new ARMFloatRegister(5, false);
    public static final ARMFloatRegister S6 = new ARMFloatRegister(6, false);
    public static final ARMFloatRegister S7 = new ARMFloatRegister(7, false);
    public static final ARMFloatRegister S8 = new ARMFloatRegister(8, false);
    public static final ARMFloatRegister S9 = new ARMFloatRegister(9, false);
    public static final ARMFloatRegister S10 = new ARMFloatRegister(10, false);
    public static final ARMFloatRegister S11 = new ARMFloatRegister(11, false);
    public static final ARMFloatRegister S12 = new ARMFloatRegister(12, false); 
    public static final ARMFloatRegister S13 = new ARMFloatRegister(13, false); 
    public static final ARMFloatRegister S14 = new ARMFloatRegister(14, false); 
    public static final ARMFloatRegister S15 = new ARMFloatRegister(15, false);
    public static final ARMFloatRegister S16 = new ARMFloatRegister(16, false);
    public static final ARMFloatRegister S17 = new ARMFloatRegister(17, false);
    public static final ARMFloatRegister S18 = new ARMFloatRegister(18, false);
    public static final ARMFloatRegister S19 = new ARMFloatRegister(19, false);
    public static final ARMFloatRegister S20 = new ARMFloatRegister(20, false);
    public static final ARMFloatRegister S21 = new ARMFloatRegister(21, false);
    public static final ARMFloatRegister S22 = new ARMFloatRegister(22, false);
    public static final ARMFloatRegister S23 = new ARMFloatRegister(23, false);
    public static final ARMFloatRegister S24 = new ARMFloatRegister(24, false);
    public static final ARMFloatRegister S25 = new ARMFloatRegister(25, false);
    public static final ARMFloatRegister S26 = new ARMFloatRegister(26, false);
    public static final ARMFloatRegister S27 = new ARMFloatRegister(27, false);
    public static final ARMFloatRegister S28 = new ARMFloatRegister(28, false);
    public static final ARMFloatRegister S29 = new ARMFloatRegister(29, false);
    public static final ARMFloatRegister S30 = new ARMFloatRegister(30, false);
    public static final ARMFloatRegister S31 = new ARMFloatRegister(31, false);
    
    // Double precision registers D0-D15
    public static final ARMFloatRegister D0 = new ARMFloatRegister(0, true);
    public static final ARMFloatRegister D1 = new ARMFloatRegister(1, true);
    public static final ARMFloatRegister D2 = new ARMFloatRegister(2, true);
    public static final ARMFloatRegister D3 = new ARMFloatRegister(3, true);
    public static final ARMFloatRegister D4 = new ARMFloatRegister(4, true);
    public static final ARMFloatRegister D5 = new ARMFloatRegister(5, true);
    public static final ARMFloatRegister D6 = new ARMFloatRegister(6, true);
    public static final ARMFloatRegister D7 = new ARMFloatRegister(7, true);
    public static final ARMFloatRegister D8 = new ARMFloatRegister(8, true);
    public static final ARMFloatRegister D9 = new ARMFloatRegister(9, true);
    public static final ARMFloatRegister D10 = new ARMFloatRegister(10, true);
    public static final ARMFloatRegister D11 = new ARMFloatRegister(11, true);
    public static final ARMFloatRegister D12 = new ARMFloatRegister(12, true);
    public static final ARMFloatRegister D13 = new ARMFloatRegister(13, true);
    public static final ARMFloatRegister D14 = new ARMFloatRegister(14, true);
    public static final ARMFloatRegister D15 = new ARMFloatRegister(15, true);
    
    
    //Get single-precision register by number (0-31)
    public static ARMFloatRegister getS(int number) 
    {
        switch (number) 
        {
            case 0:  return S0;
            case 1:  return S1;
            case 2:  return S2;
            case 3:  return S3;
            case 4:  return S4;
            case 5:  return S5;
            case 6:  return S6;
            case 7:  return S7;
            case 8:  return S8;
            case 9:  return S9;
            case 10: return S10;
            case 11: return S11;
            case 12: return S12;
            case 13: return S13;
            case 14: return S14;
            case 15: return S15;
            case 16: return S16;
            case 17: return S17;
            case 18: return S18;
            case 19: return S19;
            case 20: return S20;
            case 21: return S21;
            case 22: return S22;
            case 23: return S23;
            case 24: return S24;
            case 25: return S25;
            case 26: return S26;
            case 27: return S27;
            case 28: return S28;
            case 29: return S29;
            case 30: return S30;
            case 31: return S31;
            default: throw new IllegalArgumentException("Invalid S register number: " + number);
        }
    }
    
    //Get double-precision register by number (0-15)
    public static ARMFloatRegister getD(int number) 
    {
        switch (number) 
        {
            case 0:  return D0;
            case 1:  return D1;
            case 2:  return D2;
            case 3:  return D3;
            case 4:  return D4;
            case 5:  return D5;
            case 6:  return D6;
            case 7:  return D7;
            case 8:  return D8;
            case 9:  return D9;
            case 10: return D10;
            case 11: return D11;
            case 12: return D12;
            case 13: return D13;
            case 14: return D14;
            case 15: return D15;
            default: throw new IllegalArgumentException("Invalid D register number: " + number);
        }
    }
    
    @Override
    public String toString() 
    {
        return (isDouble ? "D" : "S") + number;
    }
}
