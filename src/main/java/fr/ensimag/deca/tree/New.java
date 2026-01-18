package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.NEW;

public class New extends AbstractExpr{
    private final AbstractIdentifier className;

    public New(AbstractIdentifier className){
        this.className = className;
    }
    @Override
    public Type verifyExpr3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError{
                Type typeOfClass = className.getType();
                if (!typeOfClass.isClass()){
                    throw new ContextualError(className.getName()+" n'est pas une classe", this.getLocation());
                }
                this.setType(typeOfClass);
                return typeOfClass;
            }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        ClassDefinition classDef = ((ClassType) this.getType()).getDefinition();
        int size = classDef.getNumberOfFields();
        compiler.addInstruction(new NEW(size, register));
        // TODO: Initialise les champs aux valeurs par défaut
        // pour l'instant, on présume les valeurs initalisées à  par New ou autre
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        s.print("new ");
        className.decompile(s);
        s.print("()");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        className.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        className.iter(f);
    }
    
}
