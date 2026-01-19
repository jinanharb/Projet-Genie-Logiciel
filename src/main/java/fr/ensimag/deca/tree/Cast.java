package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.tools.IndentPrintStream;

public class Cast extends AbstractExpr{
    
    private AbstractIdentifier typeCast;
    private AbstractExpr exprCast;
    

    public Cast(AbstractIdentifier typeCast, AbstractExpr exprCast){
        this.typeCast = typeCast;
        this.exprCast = exprCast;
    }

    @Override
    public Type verifyExpr3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError{
        Type type1 = this.exprCast.verifyExpr3(compiler, localEnv, currentClass);
        Type type2 = this.typeCast.verifyType3(compiler);
        if (type1.isVoid()){
            throw new ContextualError("On ne peut pas convertir en void", this.getLocation());
        }

        boolean assign1 = false;
        boolean assign2 = false;

        if (type1.isFloat() && type2.isInt()){
            assign1 = true;
        } else if (type1.isClassOrNull() && type2.isClass()){
            assign1 = ((ClassType) type1).isSubClassOf((ClassType) type2);
        }

        if (type2.isFloat() && type1.isInt()){
            assign2 = true;
        } else if (type2.isClass() && type1.isClass()){
            assign2 = ((ClassType) type2).isSubClassOf((ClassType) type1);
        }

        if (!assign1 && !assign2){
            throw new ContextualError( " Types incompatibles pour le cast : " + type1 + " et " + type2,
                this.getLocation());
        }
        
        this.setType(type2);
        return type2;
    }

    @Override
    public void decompile(IndentPrintStream s) {
       throw new UnsupportedOperationException("not yet implemented");
        }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        typeCast.prettyPrint(s, prefix, false);
        exprCast.prettyPrint(s, prefix, true);}

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("not yet implemented");
    }
}
