package fr.ensimag.arm.pseudocode;

public class ARMLabelOperand extends ARMOperand 
{
    private String label;

    public ARMLabelOperand(String label) 
    {
        this.label = label;
    }

    @Override
    public String toString() 
    {
        return "=" + label;
    }
}