// mirroring IMAProgram implementation for ARM architecture


package fr.ensimag.arm.pseudocode;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.LinkedList;

/**
 * Abstract representation of an ARM program, i.e. set of Lines.
 *
 * @author gl18
 * @date 01/01/2026
 */
public class ARMProgram {
    private final LinkedList<AbstractLine> lines = new LinkedList<AbstractLine>();

    public void add(AbstractLine line) {
        lines.add(line);
    }

    public void addComment(String s) {
        lines.add(new Line(s));
    }

    public void addLabel(Label l) {
        lines.add(new Line(l));
    }

    public void addARMInstruction(Instruction i) {
        lines.add(new Line(i));
    }

    public void addARMInstruction(Instruction i, String s) {
        lines.add(new Line(null, i, s));
    }

    /**
     * Append the content of program p to the current program. The new program
     * and p may or may not share content with this program, so p should not be
     * used anymore after calling this function.
     */
    public void append(ARMProgram p) {
        lines.addAll(p.lines);
    }
    
    public int getSize() {
        return lines.size();
    }
    
    public void insertAt(int position, AbstractLine line) {
        lines.add(position, line);
    }
    
    /**
     * Add a line at the front of the program.
     */
    public void addFirst(AbstractLine l) {
        lines.addFirst(l);
    }

    public void display(PrintStream s) {
        for (AbstractLine l: lines) {
            l.display(s);
        }
    }

    public String display() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream s = new PrintStream(out);
        display(s);
        return out.toString();
    }

    public void addFirst(Instruction i) {
        addFirst(new Line(i));
    }
    
    public void addFirst(Instruction i, String comment) {
        addFirst(new Line(null, i, comment));
    }
}
