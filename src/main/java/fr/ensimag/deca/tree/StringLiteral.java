package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.ImmediateString;
import fr.ensimag.ima.pseudocode.instructions.WSTR;
import fr.ensimag.ima.pseudocode.instructions.LEA;

/**
 * String literal
 *
 * @author gl18
 * @date 01/01/2026
 */
public class StringLiteral extends AbstractStringLiteral {

    @Override
    public String getValue() {
        return value;
    }

    private String value;

    public StringLiteral(String value) {
        Validate.notNull(value);
        this.value = value;
    }

    @Override
    public Type verifyExpr3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type stringType = compiler.environmentType.STRING;
        this.setType(stringType);
        return stringType;
    }

    @Override
    protected void codeGenPrint(DecacCompiler compiler) {
        compiler.addInstruction(new WSTR(new ImmediateString(value)));
    }

    @Override
    protected void codeGenPrintARM(DecacCompiler compiler) 
    {
        // Add string to data section and get label
        String label = compiler.addDataString(getValue());
        
        // Load address of string into R1
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(
            fr.ensimag.arm.pseudocode.ARMRegister.getR(1), 
            new fr.ensimag.arm.pseudocode.ARMLabelOperand(label)));
        
        // Get string length
        int length = getValue().length() - 2; // Remove quotes from length
        
        // write(1, string, length) syscall
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(
            fr.ensimag.arm.pseudocode.ARMRegister.getR(0), 
            new fr.ensimag.arm.pseudocode.ARMImmediateInteger(1))); // stdout
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(
            fr.ensimag.arm.pseudocode.ARMRegister.getR(2), 
            new fr.ensimag.arm.pseudocode.ARMImmediateInteger(length))); // length
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(
            fr.ensimag.arm.pseudocode.ARMRegister.getR(7), 
            new fr.ensimag.arm.pseudocode.ARMImmediateInteger(4))); // sys_write
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SWI(
            new fr.ensimag.arm.pseudocode.ARMImmediateInteger(0)));
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, fr.ensimag.ima.pseudocode.GPRegister register) {
        // charge l'adresse du string literal dans le registre
        compiler.addInstruction(new LEA(new ImmediateString(value), register));
    }

    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("not yet implemented");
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
    String prettyPrintNode() {
        return "StringLiteral (" + value + ")";
    }

}
