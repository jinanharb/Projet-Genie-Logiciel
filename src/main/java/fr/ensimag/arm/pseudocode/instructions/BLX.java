package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Instruction;
import fr.ensimag.arm.pseudocode.ARMRegister;

//BLX (Branch with Link and Exchange), Calls a function at the address in a register, saving return address in LR
public class BLX extends Instruction 
{
    private ARMRegister register;

    public BLX(ARMRegister register) 
    {
        this.register = register;
    }

    @Override
    public String getName() 
    {
        return "BLX";
    }

    @Override
    public void displayOperands(PrintStream s) 
    {
        s.print(" ");
        s.print(register.toString());
    }
}
