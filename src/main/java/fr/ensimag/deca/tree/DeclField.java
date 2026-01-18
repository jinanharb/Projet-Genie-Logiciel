package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.STORE;

public class DeclField extends AbstractDeclField{
    
    final private AbstractIdentifier type;
    final private AbstractIdentifier fieldName;
    final private AbstractInitialization initialization;
<<<<<<< HEAD
    final private Visibility visi;

    public DeclField(AbstractIdentifier type, Visibility visi, AbstractIdentifier fieldName, AbstractInitialization initialization) {
=======
    final private Visibility visibility;

    public DeclField(AbstractIdentifier type, AbstractIdentifier fieldName, AbstractInitialization initialization,
        Visibility visibility) {
>>>>>>> refs/remotes/origin/Avec-objet
        Validate.notNull(type);
        Validate.notNull(fieldName);
        Validate.notNull(initialization);
        Validate.notNull(visi);
        this.type = type;
        this.fieldName = fieldName;
        this.initialization = initialization;
<<<<<<< HEAD
        this.visi = visi;
=======
        this.visibility = visibility;
>>>>>>> refs/remotes/origin/Avec-objet
    }

    @Override
    protected void verifyDeclField2(DecacCompiler compiler,
        ClassDefinition superClass, ClassDefinition currentClass)
        throws ContextualError{
            Type typeReturn = this.type.verifyType3(compiler);
                //Ajouter la condition typereturn != void
                if (typeReturn.isVoid()){
                    throw new ContextualError("Le champ " + fieldName.getName() + " ne peut pas être de type void", this.getLocation());
                }
                Symbol nameReturn = compiler.createSymbol(this.fieldName.getName().getName());

                ExpDefinition superDef = superClass.getMembers().get(fieldName.getName());

                if (superDef != null && !superDef.isField()){
                    throw new ContextualError( "Le champ " + fieldName.getName()+ " masque une methode heritee", this.getLocation());
                }

                int index;

                if (superDef != null && superDef.isField()){
                    index = ((FieldDefinition) superDef).getIndex();
                } else {
                    index = currentClass.getNumberOfFields();
                    currentClass.incNumberOfFields();
                }
                //Ajouter la definition name -> (field(visib, class ),type) à members 
                FieldDefinition def = new FieldDefinition(typeReturn, this.getLocation(), visibility, currentClass, index);
                try {
                    currentClass.getMembers().declare(nameReturn, def);
                } catch (EnvironmentExp.DoubleDefException doubleDef) {
                    throw new ContextualError("Le champ " + nameReturn +" est déja déclaré", this.getLocation());
                }
                fieldName.setDefinition(def);
        }

    @Override
    protected void verifyDeclField3(DecacCompiler compiler, ClassDefinition currentClass)
        throws ContextualError{
            Type typeField = this.type.verifyType3(compiler);
            this.initialization.verifyInitialization3(compiler, typeField, currentClass.getMembers(), currentClass);
            
        }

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