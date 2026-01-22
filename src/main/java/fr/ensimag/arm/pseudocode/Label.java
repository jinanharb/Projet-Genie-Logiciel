// mirroring IMA Label implementation for ARM architecture

package fr.ensimag.arm.pseudocode;

import org.apache.commons.lang.Validate;

/**
 *
 * @author gl18
 * @date 01/01/2026
 */

// ARM Label used in assembly code to mark positions
public class Label extends ARMOperand 
{

    @Override
    public String toString() 
    {
        return name;
    }

    public Label(String name) {
        super();
        Validate.isTrue(name.length() <= 1024, "Label name too long, not supported by IMA");
        Validate.isTrue(name.matches("^[a-zA-Z][a-zA-Z0-9_.]*$"), "Invalid label name " + name);
        this.name = name;
    }
    private String name;
}
