package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Instruction;

public class VMRS extends Instruction
{
    @Override
    protected void displayOperands(PrintStream s) 
    {
        s.print(" APSR_nzcv, FPSCR");
    }
}