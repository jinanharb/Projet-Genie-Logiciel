package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Instruction;
import fr.ensimag.arm.pseudocode.ARMRegister;

public class BX extends Instruction 
{
    private ARMRegister register;

    public BX(ARMRegister register) 
    {
        this.register = register;
    }

    @Override
    public String getName() 
    {
        return "BX";
    }

    @Override
    public void displayOperands(PrintStream s) 
    {
        s.print(" ");
        s.print(register.toString());
    }
}