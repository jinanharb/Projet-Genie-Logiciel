package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

public class DeclMethod extends AbstractDeclMethod {
    
    private AbstractIdentifier typeReturn;
    private AbstractIdentifier methodName;
    private ListDeclParam declParams;
    private AbstractMethodBody methodBody;
    private EnvironmentExp envParams;


    public DeclMethod(AbstractIdentifier typeReturn,
        AbstractIdentifier methodName,
        ListDeclParam declParams,
        AbstractMethodBody methodBody){
            this.typeReturn = typeReturn;
            this.declParams = declParams;
            this.methodName = methodName;
            this.methodBody = methodBody;
        }

    @Override
    protected void verifyDeclMethod2(DecacCompiler compiler,
         ClassDefinition superClass)
        throws ContextualError{};
    
    @Override 
    protected void verifyDeclMethod3(DecacCompiler compiler,
    EnvironmentExp localEnv, ClassDefinition currentClass)
    throws ContextualError{};
    
    @Override
    protected void codeGenDeclMethod(DecacCompiler compiler){};

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        throw new UnsupportedOperationException("Not yet supported");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("Not yet supported");
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }
}
