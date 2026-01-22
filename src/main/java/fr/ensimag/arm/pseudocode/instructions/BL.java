package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Instruction;
import fr.ensimag.arm.pseudocode.Label;

//BL (Branch with Link): Call a function, Saves return address in LR and jumps to target label
public class BL extends Instruction 
{
    private Label target;

    public BL(Label target) 
    {
        this.target = target;
    }

    @Override
    public String getName() 
    {
        return "BL";
    }

    @Override
    public void displayOperands(PrintStream s) 
    {
        s.print(" ");
        s.print(target.toString());
    }
}