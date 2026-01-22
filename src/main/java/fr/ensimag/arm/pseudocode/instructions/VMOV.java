package fr.ensimag.arm.pseudocode.instructions;

import java.io.PrintStream;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.BinaryInstruction;
import fr.ensimag.arm.pseudocode.TernaryInstruction;
import fr.ensimag.arm.pseudocode.Instruction;
import org.apache.commons.lang.Validate;

/**
 * VMOV instruction: supports both 2-operand and 3-operand forms
 * 2-operand: VMOV Rd, Sn or VMOV Sd, Rm
 * 3-operand: VMOV Rd, Rd2, Dm (move double to two ARM registers)
 */
public class VMOV extends Instruction
{
    private ARMOperand op1;
    private ARMOperand op2;
    private ARMOperand op3; // null for 2-operand form
    
    // 2-operand constructor
    public VMOV(ARMOperand dest, ARMOperand src)
    {
        Validate.notNull(dest);
        Validate.notNull(src);
        this.op1 = dest;
        this.op2 = src;
        this.op3 = null;
    }
    
    // 3-operand constructor (for Dm -> Rd, Rd2)
    public VMOV(ARMOperand dest1, ARMOperand dest2, ARMOperand src)
    {
        Validate.notNull(dest1);
        Validate.notNull(dest2);
        Validate.notNull(src);
        this.op1 = dest1;
        this.op2 = dest2;
        this.op3 = src;
    }

    @Override
    public String getName() 
    {
        return "VMOV";
    }
    
    @Override
    protected void displayOperands(PrintStream s) 
    {
        s.print(" ");
        s.print(op1);
        s.print(", ");
        s.print(op2);
        if (op3 != null) {
            s.print(", ");
            s.print(op3);
        }
    }
}