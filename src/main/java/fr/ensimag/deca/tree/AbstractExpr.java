package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.RegisterController;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.WINT;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WFLOAT;
import fr.ensimag.ima.pseudocode.instructions.WSTR;
import fr.ensimag.deca.tree.ConvFloat;


/**
 * Expression, i.e. anything that has a value.
 *
 * @author gl18
 * @date 01/01/2026
 */
public abstract class AbstractExpr extends AbstractInst {
    /**
     * @return true if the expression does not correspond to any concrete token
     * in the source code (and should be decompiled to the empty string).
     */
    boolean isImplicit() {
        return false;
    }

    /**
     * Get the type decoration associated to this expression (i.e. the type computed by contextual verification).
     */
    public Type getType() {
        return type;
    }

    protected void setType(Type type) {
        Validate.notNull(type);
        this.type = type;
    }
    private Type type;

    @Override
    protected void checkDecoration() {
        if (getType() == null) {
            throw new DecacInternalError("Expression " + decompile() + " has no Type decoration");
        }
    }

    /**
     * Verify the expression for contextual error.
     * 
     * implements non-terminals "expr" and "lvalue" 
     *    of [SyntaxeContextuelle] in pass 3
     *
     * @param compiler  (contains the "env_types" attribute)
     * @param localEnv
     *            Environment in which the expression should be checked
     *            (corresponds to the "env_exp" attribute)
     * @param currentClass
     *            Definition of the class containing the expression
     *            (corresponds to the "class" attribute)
     *             is null in the main bloc.
     * @return the Type of the expression
     *            (corresponds to the "type" attribute)
     */
    public abstract Type verifyExpr3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError;

    /**
     * Verify the expression in right hand-side of (implicit) assignments 
     * 
     * implements non-terminal "rvalue" of [SyntaxeContextuelle] in pass 3
     *
     * @param compiler  contains the "env_types" attribute
     * @param localEnv corresponds to the "env_exp" attribute
     * @param currentClass corresponds to the "class" attribute
     * @param expectedType corresponds to the "type1" attribute            
     * @return this with an additional ConvFloat if needed...
     */
    public AbstractExpr verifyRValue3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass, 
            Type expectedType)
            throws ContextualError {
        Type type2 = this.verifyExpr3(compiler, localEnv, currentClass);
        if (type2.sameType(expectedType)){
            return this;
        }       
        if (expectedType.isFloat() && type2.isInt()){
            ConvFloat convf = new ConvFloat(this);
            convf.setType(expectedType);
            return convf;
            
        }
        
        throw new ContextualError("La variable n'est pas de type " + type2 + " mais de type " + expectedType , this.getLocation());
        
    }
    
    
    @Override
    protected void verifyInst3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        this.verifyExpr3(compiler, localEnv, currentClass);
    }

    /**
     * Verify the expression as a condition, i.e. check that the type is
     * boolean.
     *
     * @param localEnv
     *            Environment in which the condition should be checked.
     * @param currentClass
     *            Definition of the class containing the expression, or null in
     *            the main program.
     */
    void verifyCondition3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type typeCond = this.verifyExpr3(compiler, localEnv, currentClass);
        if (!typeCond.isBoolean()){
            throw new ContextualError("La condition n'est pas booléenne", this.getLocation());
        }
    }

    /**
     * Genere du code qui calcule la value de cette expression et la place
     * dans le registre.
     */
    protected void codeGenExpr(fr.ensimag.deca.DecacCompiler compiler, fr.ensimag.ima.pseudocode.GPRegister register) 
    {
            // IMA implementation
            if (this instanceof NullLiteral) {
            compiler.addInstruction(new LOAD(0, register));
            return;
        }
        throw new UnsupportedOperationException("codeGenExpr not implemented for " + this.getClass().getSimpleName());
    }

    // added for ARM
    //generates code to compute expression and place result in ARM register
    protected void codeGenExprARM(fr.ensimag.deca.DecacCompiler compiler, fr.ensimag.arm.pseudocode.ARMOperand register) 
    {
        if (this instanceof NullLiteral) 
        {
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(register, new fr.ensimag.arm.pseudocode.ARMImmediateInteger(0)));
            return;
        }           
        throw new UnsupportedOperationException("codeGenExprARM not implemented for " + this.getClass().getSimpleName());
    }

    // Generate ARM code to print this expression
    protected void codeGenPrintARM(DecacCompiler compiler) 
    {
        if (getType().isInt()) 
        {
            codeGenExprARM(compiler, fr.ensimag.arm.pseudocode.ARMRegister.getR(0));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BL(new fr.ensimag.arm.pseudocode.Label("print_int")));
        } else if (getType().isFloat()) 
        {
            codeGenExprARM(compiler, fr.ensimag.arm.pseudocode.ARMFloatRegister.getS(0));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BL(new fr.ensimag.arm.pseudocode.Label("print_float")));
        }
    }

    /**
     * Generate code to print the expression
     *
     * @param compiler
     */
    protected void codeGenPrint(DecacCompiler compiler) {
        // Affichgage par defaut: evalue l'expression dans R1 puis print selon le type
    
        //on calcule l expression et on le force dans R1
        this.codeGenExpr(compiler, Register.R1);
        Type t = this.getType();

        //Comme le boolean est considere comme pouvant valoir 0 ou 1
        //on le met ensemble avec les entiers  
        if (t.isInt()|| t.isBoolean()) {
            compiler.addInstruction(new WINT());
        } else if (t.isFloat()) {
            compiler.addInstruction(new WFLOAT());
            
        } else {
            throw new UnsupportedOperationException("print not implemented for type " + t);
        }
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        
    RegisterController controller= compiler.getRegisterController();

    GPRegister register = controller.getFreeRegister();

    this.codeGenExpr(compiler, register);

    controller.releaseRegister(); 
    }
    

    @Override
    protected void decompileInst(IndentPrintStream s) {
        decompile(s);
        s.print(";");
    }

    @Override
    protected void prettyPrintType(PrintStream s, String prefix) {
        Type t = getType();
        if (t != null) {
            s.print(prefix);
            s.print("type: ");
            s.print(t);
            s.println();
        }
    }
}
