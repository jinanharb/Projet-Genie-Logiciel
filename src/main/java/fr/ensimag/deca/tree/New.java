package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.RegisterController;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.NEW;
import fr.ensimag.ima.pseudocode.instructions.STORE;

public class New extends AbstractExpr{
    private final AbstractIdentifier className;

    public New(AbstractIdentifier className){
        this.className = className;
    }
    @Override
    public Type verifyExpr3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError{
                Type typeOfClass = className.verifyType3(compiler);
                if (!typeOfClass.isClass()){
                    throw new ContextualError(className.getName()+" n'est pas une classe", this.getLocation());
                }
                this.setType(typeOfClass);
                return typeOfClass;
            }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        ClassDefinition classDef = ((ClassType) this.getType()).getDefinition();
        int size = classDef.getNumberOfFields() + 1; // +1 for vtable
        compiler.addInstruction(new NEW(size, register));
        // Set le pointeur de vtable
        Label vtableLabel = new Label("vtable_" + className.getName().getName());
        RegisterController rc = compiler.getRegisterController();
        GPRegister temp = rc.getFreeRegister();
        compiler.addInstruction(new LEA(new RegisterOffset(0, GPRegister.GB), temp));
        compiler.addInstruction(new STORE(temp, new RegisterOffset(0, register)));
        // On commence à l'offset 1 car l'offset 0 est réservé à la vtable
        compiler.addInstruction(new LOAD(0, temp)); // Charger la valeur 0 dans un registre temporaire
        for (int i = 1; i < size; i++) {
            compiler.addInstruction(new STORE(temp, new RegisterOffset(i, register)));
        }
        rc.releaseRegister();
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
