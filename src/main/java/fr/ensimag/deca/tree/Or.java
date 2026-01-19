package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.BNE;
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
public class Or extends AbstractOpBool {

    public Or(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register)
    {


        int labelCounter = compiler.getLabelCounter();
        Label endLabel = new Label("and_end_" + labelCounter);
        Label trueLabel = new Label("or_true_" + labelCounter);

        getLeftOperand().codeGenExpr(compiler, register);

        //si la composante de gauche est vraie vrai ou n importe quoi donnne vrai donc 
        //on saute a vrai 
        compiler.addInstruction(new CMP(new ImmediateInteger(0), register));
        compiler.addInstruction(new BNE(trueLabel));

        //sinon si le resultat de gauche est faux on calcule celui de droite
        //la valeur de celle ci vient ecraser la premiere dans register
        getRightOperand().codeGenExpr(compiler, register);

        //a ce stade le resultat depend uniquement de la valeur de droite

        //on cherche si la composante de droite est vraie 
        //dans le cas echeant on saute a vrai 
        compiler.addInstruction(new CMP(new ImmediateInteger(0), register));
        compiler.addInstruction(new BNE(trueLabel));

        //la on est sur que le resultat est faux 
        compiler.addInstruction(new BRA(endLabel));

        //pour que l on sache ou sauter on ajoute le label
        compiler.addLabel(trueLabel);
        //on stocke 1 dans le resultat
        compiler.addInstruction(new LOAD( new ImmediateInteger(1), register));

        compiler.addLabel(endLabel);
    }

    // added for ARM
    @Override
    public void codeGenExprARM(DecacCompiler compiler, ARMOperand register)
    {
        int labelCounter = compiler.getLabelCounter();
        fr.ensimag.arm.pseudocode.Label endLabel = new fr.ensimag.arm.pseudocode.Label("or_end_" + labelCounter);
        fr.ensimag.arm.pseudocode.Label trueLabel = new fr.ensimag.arm.pseudocode.Label("or_true_" + labelCounter);

        getLeftOperand().codeGenExprARM(compiler, register);

        // si left pas 0, jump(short-circuit) to trueLabel
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP((ARMRegister) register, new ARMImmediateInteger(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BNE(trueLabel));

        // sinon on evalue right
        getRightOperand().codeGenExprARM(compiler, register);
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP((ARMRegister) register, new ARMImmediateInteger(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BNE(trueLabel));

        // la on est sur que le resultat est faux
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(endLabel));

        // trueLabel: on stocke 1 dans le resultat
        compiler.addARMLabel(trueLabel);
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV((ARMRegister) register, new ARMImmediateInteger(1)));

        // endLabel
        compiler.addARMLabel(endLabel);
    }

    @Override
    protected String getOperatorName() {
        return "||";
    }


}
