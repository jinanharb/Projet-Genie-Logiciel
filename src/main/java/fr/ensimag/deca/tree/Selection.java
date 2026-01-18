package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

public class Selection extends AbstractLValue {

    public Selection(AbstractExpr expr, AbstractIdentifier i) {
        Validate.notNull(expr);
        Validate.notNull(i);
        this.expr = expr;
        this.i = i;

    }
    
    @Override
    public Type verifyExpr3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type exprType = this.expr.verifyExpr3(compiler, localEnv, currentClass);
        if (!exprType.isClass()){
            throw new ContextualError("L'expression " + expr + " n'est pas une classe", this.getLocation());
        }
        ClassDefinition class2 = ((ClassType) exprType).getDefinition(); 
          
        
        if (class2.getMembers().get(i.getName()) == null){
            throw new ContextualError("Le champ "+ i.getName()+ " n'est pas defini dans le classe " + class2,
        this.getLocation());
        }

        FieldDefinition fieldDef = class2.getMembers().get(i.getName()).asFieldDefinition(i.getName() + " n'est pas un champ", this.getLocation());
        i.setDefinition(fieldDef);
        Visibility fieldVisib = this.i.getFieldDefinition().getVisibility();

        if (fieldVisib == Visibility.PROTECTED){
            if (!((ClassType) exprType).isSubClassOf(currentClass.getType())){
                throw new ContextualError("La classe n'est pas un sous-type de" + currentClass, this.getLocation()); 
            }

            ClassDefinition containingClass = i.getFieldDefinition().getContainingClass();
            if (!currentClass.getType().isSubClassOf(containingClass.getType())){
                throw new ContextualError("Le champ " + i.getName() +" ne peut pas etre accede par " + currentClass,
            this.getLocation());
            }
        }
        this.setType(fieldDef.getType());
        return fieldDef.getType();
    }   

    @Override
    protected void codeGenExpr(DecacCompiler compiler, fr.ensimag.ima.pseudocode.GPRegister register) {
        // Charge la valeur du champs dans le registre
        FieldDefinition fieldDef = i.getFieldDefinition();
        compiler.addInstruction(new LOAD(fieldDef.getOperand(), register));
    }

    public AbstractExpr expr;
    public AbstractIdentifier i;

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    public void decompile(IndentPrintStream s) {
        this.expr.decompile(s);
        s.print(".");
        this.i.decompile(s);
    }

}

