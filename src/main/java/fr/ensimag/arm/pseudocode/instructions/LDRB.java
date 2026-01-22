package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.Instruction;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegisterOffset;
import fr.ensimag.arm.pseudocode.ARMRegisterIndexed;

//LDRB (Load Register Byte), Load byte from memory
public class LDRB extends Instruction {
    private ARMOperand dest;
    private ARMOperand address;

    public LDRB(ARMOperand dest, ARMRegisterOffset offset) {
        this.dest = dest;
        this.address = offset;
    }
    
    public LDRB(ARMOperand dest, ARMRegisterIndexed indexed) {
        this.dest = dest;
        this.address = indexed;
    }

    @Override
    public String getName() {
        return "LDRB";
    }

    @Override
    public void displayOperands(PrintStream s) {
        s.print(" ");
        s.print(dest.toString());
        s.print(", ");
        s.print(address.toString());
    }
}
