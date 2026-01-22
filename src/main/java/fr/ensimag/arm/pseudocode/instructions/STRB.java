package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Instruction;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegisterOffset;
import fr.ensimag.arm.pseudocode.ARMRegisterIndexed;

//STRB (Store Register Byte); Store byte to memory
public class STRB extends Instruction {
    private ARMOperand source;
    private ARMOperand address;

    public STRB(ARMOperand source, ARMRegisterOffset offset) {
        this.source = source;
        this.address = offset;
    }
    
    public STRB(ARMOperand source, ARMRegisterIndexed indexed) {
        this.source = source;
        this.address = indexed;
    }

    @Override
    public String getName() {
        return "STRB";
    }

    @Override
    public void displayOperands(PrintStream s) {
        s.print(" ");
        s.print(source.toString());
        s.print(", ");
        s.print(address.toString());
    }
}
