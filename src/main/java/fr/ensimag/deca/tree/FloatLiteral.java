package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.FLOAT;
import fr.ensimag.ima.pseudocode.ImmediateFloat;;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;
import fr.ensimag.arm.pseudocode.ARMImmediateFloat;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;
import fr.ensimag.arm.pseudocode.instructions.VMOV;
import fr.ensimag.arm.pseudocode.instructions.LDR;


/**
 * Single precision, floating-point literal
 *
 * @author gl18
 * @date 01/01/2026
 */
public class FloatLiteral extends AbstractExpr {

    public float getValue() {
        return value;
    }

    private float value;

    public FloatLiteral(float value) {
        Validate.isTrue(!Float.isInfinite(value),
                "literal values cannot be infinite");
        Validate.isTrue(!Float.isNaN(value),
                "literal values cannot be NaN");
        this.value = value;
    }

    @Override
    public Type verifyExpr3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type floatType = compiler.environmentType.FLOAT;
        this.setType(floatType);
        return floatType;    
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print(java.lang.Float.toHexString(value));
    }

    @Override
    String prettyPrintNode() {
        return "Float (" + getValue() + ")";
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        compiler.addInstruction(new LOAD(new ImmediateFloat(this.getValue()), register));
    }

    // added for ARM 
    @Override
    protected void codeGenExprARM(DecacCompiler compiler, ARMOperand register) 
    {
        ARMFloatRegister floatReg = (ARMFloatRegister) register;
        
        // Convert float to IEEE-754 32-bit representation
        int bits = Float.floatToRawIntBits(this.getValue());
        
        // Load IEEE-754 bits into a temporary ARM register (R2)
        ARMRegister tempReg = ARMRegister.getR(2);
        compiler.addARMInstruction(new LDR(tempReg, new ARMImmediateInteger(bits, true)));
        
        // Move from ARM register to VFP register
        compiler.addARMInstruction(new VMOV(floatReg, tempReg));
    }

    @Override
    protected void codeGenPrintARM(DecacCompiler compiler) {
        codeGenExprARM(compiler, ARMFloatRegister.getS(0));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BL(
            new fr.ensimag.arm.pseudocode.Label("print_float")));
    }
}
