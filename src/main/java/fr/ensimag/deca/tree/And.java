package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
// added for ARM
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMLabelOperand;


/**
 *
 * @author gl18
 * @date 01/01/2026
 */
public class And extends AbstractOpBool {

    public And(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register)
    {
        int labelCounter = compiler.getLabelCounter();
        Label endLabel = new Label("and_end_" + labelCounter);
        Label falseLabel = new Label("and_false_" + labelCounter);

        getLeftOperand().codeGenExpr(compiler, register);

        compiler.addInstruction(new CMP(new ImmediateInteger(0), register));

        compiler.addInstruction(new BEQ(falseLabel));

        getRightOperand().codeGenExpr(compiler, register);

        compiler.addInstruction(new BRA(endLabel));

        compiler.addLabel(falseLabel);

        compiler.addInstruction(new LOAD( new ImmediateInteger(0), register));

        compiler.addLabel(endLabel);
    }

    @Override
    public void codeGenExprARM(DecacCompiler compiler, ARMOperand register)
    {
        int labelCounter = compiler.getLabelCounter();
        fr.ensimag.arm.pseudocode.Label endLabel = new fr.ensimag.arm.pseudocode.Label("and_end_" + labelCounter);
        fr.ensimag.arm.pseudocode.Label falseLabel = new fr.ensimag.arm.pseudocode.Label("and_false_" + labelCounter);

        getLeftOperand().codeGenExprARM(compiler, register);

        //If left operand is 0, jump(short-circuit) to falseLabel
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP((ARMRegister) register, new ARMImmediateInteger(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BEQ(falseLabel));

        // if not check right operand
        getRightOperand().codeGenExprARM(compiler, register);

        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(endLabel));

        // falseLabel: set register to 0
        compiler.addARMLabel(falseLabel);
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV((ARMRegister) register, new ARMImmediateInteger(0)));

        // endLabel:
        compiler.addARMLabel(endLabel);
    }

    @Override
    protected String getOperatorName() {
        return "&&";
    }


}
