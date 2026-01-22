package fr.ensimag.arm.pseudocode;

/**
 * 
 * @author gl18
 * @date 01/01/2026
 */

// ARM Register list for PUSH/POP instructions
public class ARMRegisterList extends ARMOperand 
{
    private String registerList;

    public ARMRegisterList(String registerList) 
    {
        this.registerList = registerList;
    }

    @Override
    public String toString() 
    {
        return registerList;
    }
}
