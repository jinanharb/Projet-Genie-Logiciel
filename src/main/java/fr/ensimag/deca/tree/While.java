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
 *
 * @author gl18
 * @date 01/01/2026
 */
public class While extends AbstractInst {
    private AbstractExpr condition;
    private ListInst body;

    public AbstractExpr getCondition() {
        return condition;
    }

    public ListInst getBody() {
        return body;
    }

    public While(AbstractExpr condition, ListInst body) {
        Validate.notNull(condition);
        Validate.notNull(body);
        this.condition = condition;
        this.body = body;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        int id = compiler.getLabelCounter();
        Label startLabel = new Label("while_start_" + id);
        Label endLabel = new Label("while_end_" + id);

        // début de la boucle
        compiler.addLabel(startLabel);
        // evalue la condition dans R1
        condition.codeGenExpr(compiler, Register.R1);
        // if condition == 0 jump a la fin
        compiler.addInstruction(new CMP(new ImmediateInteger(0), Register.R1));
        compiler.addInstruction(new BEQ(endLabel));
        // corps de la boucle
        body.codeGenListInst(compiler);
        // jump au debut
        compiler.addInstruction(new BRA(startLabel));
        // label de fin
        compiler.addLabel(endLabel);
    }

    // added for ARM
    @Override
    protected void codeGenInstARM(DecacCompiler compiler) 
    {
        int id = compiler.getLabelCounter();
        fr.ensimag.arm.pseudocode.Label startLabel = new fr.ensimag.arm.pseudocode.Label("while_start_" + id);
        fr.ensimag.arm.pseudocode.Label endLabel = new fr.ensimag.arm.pseudocode.Label("while_end_" + id);

        // début de la boucle
        compiler.addARMLabel(startLabel);

        // evalue la condition dans R0
        condition.codeGenExprARM(compiler, ARMRegister.R0);

        // if condition == 0 jump a la fin
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP(ARMRegister.R0, new ARMImmediateInteger(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BEQ(endLabel));

        // corps de la boucle
        body.codeGenListInstARM(compiler);

        // jump au debut
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(startLabel));

        // label de fin
        compiler.addARMLabel(endLabel);
    }

    @Override
    protected void verifyInst3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        this.getCondition().verifyCondition3(compiler, localEnv, currentClass);
        this.getBody().verifyListInst3(compiler, localEnv, currentClass, returnType);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("while (");
        getCondition().decompile(s);
        s.println(") {");
        s.indent();
        getBody().decompile(s);
        s.unindent();
        s.print("}");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        condition.iter(f);
        body.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        condition.prettyPrint(s, prefix, false);
        body.prettyPrint(s, prefix, true);
    }

}
