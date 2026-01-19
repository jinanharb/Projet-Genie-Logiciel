package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;

public class InstanceOf extends AbstractExpr {
    
    private AbstractIdentifier typeInstance;
    private AbstractExpr exprInstance;

    @Override
    public Type verifyExpr3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError{
        Type type1 = this.exprInstance.verifyExpr3(compiler, localEnv, currentClass);
        Type type2 = this.typeInstance.verifyType3(compiler);
        if (!type1.isClassOrNull() || !type2.isClass()){
            throw new ContextualError("Les deux types ne sont pas compatibles",
             this.getLocation());
        }
        this.setType(compiler.environmentType.BOOLEAN);
        return compiler.environmentType.BOOLEAN;

    }
    
    public InstanceOf(AbstractIdentifier typeInstance, AbstractExpr exprInstance){
        this.typeInstance = typeInstance;
        this.exprInstance = exprInstance;
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        typeInstance.prettyPrint(s, prefix, false);
        exprInstance.prettyPrint(s, prefix, true); 
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("not yet implemented");
    }
}
