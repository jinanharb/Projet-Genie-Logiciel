package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.arm.pseudocode.ARMOperand;

/**
 * @author gl18
 * @date 01/01/2026
 */
public class Initialization extends AbstractInitialization {

    public AbstractExpr getExpression() {
        return expression;
    }

    private AbstractExpr expression;

    public void setExpression(AbstractExpr expression) {
        Validate.notNull(expression);
        this.expression = expression;
    }

    public Initialization(AbstractExpr expression) {
        Validate.notNull(expression);
        this.expression = expression;
    }

    @Override
    protected void verifyInitialization3(DecacCompiler compiler, Type t,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
                // Vérifie l'expression et assure que le type est compatible avec t
                Type exprType = this.expression.verifyExpr3(compiler, localEnv, currentClass);
                if (exprType == null) {
                    throw new ContextualError("Initialization expression has no type", this.getLocation());
                }
                // égalité parfaite => OK
                if (exprType.sameType(t)) {
                    return;
                }
                // int implicit -> conversion en flottant OK
                if (exprType.isInt() && t.isFloat()) {
                    ConvFloat convf = new ConvFloat(this.expression);

                    //on set le type pour ne pas avoir de probleme dans codegen
                    //mais si l abre s affiche pour la partie c elle sera fausse 
                    convf.setType(t);
                    //en cpu les flottant et les entiers ne s ecrivent de la meme maniere 
                    //on met donc a jour l ecriture de l expression
                    this.expression = convf;
                    return;
                }
                throw new ContextualError("Incompatible types in initialization: expected " + t + " but got " + exprType, this.getLocation());
    }


    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        expression.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        expression.prettyPrint(s, prefix, true);
    }

    @Override
    protected void codeGenInit(DecacCompiler compiler, GPRegister register, fr.ensimag.deca.context.Type type){
        expression.codeGenExpr(compiler, register);
    }

    // added for ARM
    protected void codeGenInitARM(DecacCompiler compiler, fr.ensimag.arm.pseudocode.ARMOperand register, fr.ensimag.deca.context.Type type){
        expression.codeGenExprARM(compiler, register);
    }
}
