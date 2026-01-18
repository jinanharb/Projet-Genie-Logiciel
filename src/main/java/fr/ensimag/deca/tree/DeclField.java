package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.STORE;

public class DeclField extends AbstractDeclField{
    
    final private AbstractIdentifier type;
    final private AbstractIdentifier fieldName;
    final private AbstractInitialization initialization;
    final private Visibility visi;

    public DeclField(AbstractIdentifier type, Visibility visi, AbstractIdentifier fieldName, AbstractInitialization initialization) {
        Validate.notNull(type);
        Validate.notNull(fieldName);
        Validate.notNull(initialization);
        Validate.notNull(visi);
        this.type = type;
        this.fieldName = fieldName;
        this.initialization = initialization;
        this.visi = visi;
    }

    @Override
    protected void verifyDeclField2(DecacCompiler compiler,
        ClassDefinition superClass, ClassDefinition currentClass)
        throws ContextualError{};

    @Override
    protected void verifyDeclField3(DecacCompiler compiler,
        EnvironmentExp localEnv, ClassDefinition currentClass)
        throws ContextualError{};

    @Override
    protected void codeGenDeclField(DecacCompiler compiler){
        // Alloue l'espace global pour le champ et l'initialise si nécessaire
        FieldDefinition fieldDef = (FieldDefinition) fieldName.getDefinition();
        int k = compiler.getIncrementglobalVarRank();
        fieldDef.setOperand(new RegisterOffset(k, Register.GB));
        initialization.codeGenInit(compiler, Register.getR(2), type.getType());
        compiler.addInstruction(new STORE(Register.getR(2), fieldDef.getOperand()));
    }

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