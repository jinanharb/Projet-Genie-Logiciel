package fr.ensimag.arm.pseudocode;

import java.io.PrintStream;

/**
 *
 * @author gl18
 * @date 01/01/2026
 */

// Assembly directive (like .data, .text, .global, .asciz) for ARM architecture
public class Directive extends AbstractLine 
{
    private String directive;

    public Directive(String directive) 
    {
        this.directive = directive;
    }

    @Override
    void display(PrintStream s) 
    {
        s.println(directive);
    }
}
