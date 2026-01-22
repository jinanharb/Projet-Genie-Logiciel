// mirroring IMA AbstractLine implementation for ARM architecture

package fr.ensimag.arm.pseudocode;

import java.io.PrintStream;

/**
 * Line of a program
 *
 * @author gl18
 * @date 01/01/2026
 */
public abstract class AbstractLine {
    abstract void display(PrintStream s);
}
