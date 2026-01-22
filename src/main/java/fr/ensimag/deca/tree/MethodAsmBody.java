package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.InlinePortion;
public class MethodAsmBody extends AbstractMethodBody{
    
    private final StringLiteral stringLiteral;

    public MethodAsmBody(StringLiteral stringLiteral){
        Validate.notNull(stringLiteral);
        this.stringLiteral = stringLiteral;
        }
    
    @Override    
    protected void verifyMethodBody3(DecacCompiler compiler,
        EnvironmentExp envParams, ClassDefinition currentClass, Type returnType
    ) throws ContextualError{
        
    }

    @Override
    protected void codeGenMethodBody(DecacCompiler compiler){
        String asm_body = stringLiteral.getValue();
        compiler.add(new InlinePortion(asm_body));
    }

    // added for ARM
    @Override
    protected void codeGenMethodBodyARM(DecacCompiler compiler) 
    {
        compiler.addARMComment("Inline assembly method body (not yet supported)");
    }

     @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        stringLiteral.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        stringLiteral.iter(f);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }
}
