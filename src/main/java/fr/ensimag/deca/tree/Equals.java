package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.RegisterController;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.SEQ;
import fr.ensimag.ima.pseudocode.instructions.ADD;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;

/**
 *
 * @author gl18
 * @date 01/01/2026
 */
public class Equals extends AbstractOpExactCmp {

    public Equals(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register)
    {

        //mettre l operande de gauche dans le registre register
        getLeftOperand().codeGenExpr(compiler, register);

        //on cree le champs controlleur de registre
        RegisterController registerController = compiler.getRegisterController();

        //pour l operande de droite on cherche un registre libre
        GPRegister freeReg = registerController.getFreeRegister(); 

        if (freeReg!= null){
            getRightOperand().codeGenExpr(compiler, freeReg);
            compiler.addInstruction(new CMP(freeReg, register));
            compiler.addInstruction(new SEQ(register));
            //on libere le registre qu on vient d utiliser
            registerController.releaseRegister();
        }else{
            //on push la gauche sur la pile 
            compiler.addInstruction(new PUSH(register));

            //mettre l operande de droite dans register
            getRightOperand().codeGenExpr(compiler, register);

            //on met l operande de gauche dans R1
            compiler.addInstruction(new POP(Register.R1));

            compiler.addInstruction(new CMP( register, Register.R1));

 

            compiler.addInstruction(new SEQ(register));

        }


    }

    @Override
    public void codeGenExprARM(DecacCompiler compiler, ARMOperand register) 
    {
        //cas cmp floats
        if (getLeftOperand().getType().isFloat())
        {
            // Evaluate left operand into S0
            getLeftOperand().codeGenExprARM(compiler, ARMFloatRegister.S0);
            
            // Save left operand to S2 temporarily (don't change SP!)
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(ARMFloatRegister.S2, ARMFloatRegister.S0));   

            // Evaluate right operand into S0
            getRightOperand().codeGenExprARM(compiler, ARMFloatRegister.S0);

            // Move left back to S1 for comparison
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(ARMFloatRegister.S1, ARMFloatRegister.S2));

            // Now S1=left, S0=right. Compare left == right
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VCMP(ARMFloatRegister.S1, ARMFloatRegister.S0));
            // gerer les flags
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMRS());

            // on met le resultat dans R0 (1 si vrai, 0 sinon)
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOVEQ(ARMRegister.R0, new ARMImmediateInteger(1)));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOVNE(ARMRegister.R0, new ARMImmediateInteger(0)));
        }
        else //cas int
        {
            // Evaluate left operand into the register parameter
            getLeftOperand().codeGenExprARM(compiler, register);
            
            ARMRegister leftReg = (ARMRegister) register;

            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.R4, leftReg));

            getRightOperand().codeGenExprARM(compiler, register);

            // comparer R4 (gauche) et register (droite)
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP(ARMRegister.R4, (ARMRegister) register));

            // on met le resultat dans register (1 si vrai, 0 sinon)
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOVEQ((ARMRegister) register, new ARMImmediateInteger(1)));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOVNE((ARMRegister) register, new ARMImmediateInteger(0)));
        }
    }

    @Override
    protected String getOperatorName() {
        return "==";
    }    
    
}
