package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

public class DeclMethodAsm extends AbstractDeclMethod{

    public AbstractIdentifier type;
    public AbstractIdentifier ident;
    public ListDeclParam params;
    public String text;
    public Location location;

    public DeclMethodAsm(AbstractIdentifier type, AbstractIdentifier ident, ListDeclParam params, String text, Location location) {
        Validate.notNull(type);
        Validate.notNull(ident);
        Validate.notNull(params);
        Validate.notNull(text);
        Validate.notNull(location);
        this.type = type;
        this.ident = ident;
        this.params = params;
        this.text = text;
        this.location = location;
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
