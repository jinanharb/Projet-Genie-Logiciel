package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Label;
import fr.ensimag.arm.pseudocode.UnaryInstruction;

public class BGE extends UnaryInstruction
{
    // ARM BGE takes 1 operand, later when we call it we well send a label (which inherits from operand) as parameter
    public BGE(Label label)
    {
        super(label);  
    } 
}