package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Label;
import fr.ensimag.arm.pseudocode.UnaryInstruction;

public class BGT extends UnaryInstruction
{
    // ARM BGT takes 1 operand, later when we call it we well send a label (which inherits from operand) as parameter
    public BGT(Label label)
    {
        super(label);  
    } 
}