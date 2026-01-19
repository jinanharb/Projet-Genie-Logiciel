package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
// added for ARM
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;

/**
 * Full if/else if/else statement.
 *
 * @author gl18
 * @date 01/01/2026
 */
public class IfThenElse extends AbstractInst {
    
    private final AbstractExpr condition; 
    private final ListInst thenBranch;
    private ListInst elseBranch;

    public IfThenElse(AbstractExpr condition, ListInst thenBranch, ListInst elseBranch) {
        Validate.notNull(condition);
        Validate.notNull(thenBranch);
        Validate.notNull(elseBranch);
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }
    
    @Override
    protected void verifyInst3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        this.condition.verifyCondition3(compiler, localEnv, currentClass);
        this.thenBranch.verifyListInst3(compiler, localEnv, currentClass, returnType);
        this.elseBranch.verifyListInst3(compiler, localEnv, currentClass, returnType);

    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        // Evalue la condition dans R1
        condition.codeGenExpr(compiler, Register.R1);

        // Crée les labels
        int id = compiler.getLabelCounter();
        Label elseLabel = new Label("if_else_" + id);
        Label endLabel = new Label("if_end_" + id);
        // if condition == 0 on jump a else
        compiler.addInstruction(new CMP(new ImmediateInteger(0), Register.R1));
        compiler.addInstruction(new BEQ(elseLabel));
        // branche then
        thenBranch.codeGenListInst(compiler);
        // apres then on jump a la fin
        compiler.addInstruction(new BRA(endLabel));
        // branche else
        compiler.addLabel(elseLabel);
        elseBranch.codeGenListInst(compiler);
        // fin
        compiler.addLabel(endLabel);
    }

    // added for ARM
    @Override
    protected void codeGenInstARM(DecacCompiler compiler) 
    {
        condition.codeGenExprARM(compiler, ARMRegister.R0);

        int id = compiler.getLabelCounter();
        fr.ensimag.arm.pseudocode.Label elseLabel = new fr.ensimag.arm.pseudocode.Label("if_else_" + id);
        fr.ensimag.arm.pseudocode.Label endLabel = new fr.ensimag.arm.pseudocode.Label("if_end_" + id);

        // if condition == 0 (pas satisfaite) on jump to else
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP(ARMRegister.R0, new ARMImmediateInteger(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BEQ(elseLabel));

        // branche then
        thenBranch.codeGenListInstARM(compiler);

        // apres then on jump a la fin
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(endLabel));
        
        // branche else
        compiler.addARMLabel(elseLabel);
        elseBranch.codeGenListInstARM(compiler);

        // fin
        compiler.addARMLabel(endLabel);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        condition.iter(f);
        thenBranch.iter(f);
        elseBranch.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        condition.prettyPrint(s, prefix, false);
        thenBranch.prettyPrint(s, prefix, false);
        elseBranch.prettyPrint(s, prefix, true);
    }
}
