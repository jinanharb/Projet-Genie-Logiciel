package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.RegisterController;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.ADD;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.SUB;
//added for ARM
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.deca.codegen.ARMRegisterController;
import fr.ensimag.deca.codegen.ARMFloatRegisterController;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;

/**
 * @author gl18
 * @date 01/01/2026
 */
public class Minus extends AbstractOpArith {
    public Minus(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register)
    {
        int nbrRegistresMax = compiler.getCompilerOptions().getRegisterNumber();

        //on cree le champs controlleur de registre
        RegisterController registerController = compiler.getRegisterController();

        // mettre la valeur d'operande gauche dans register
        getLeftOperand().codeGenExpr(compiler, register);

        //pour l operande de droite on cherche un registre libre
        GPRegister freeReg = registerController.getFreeRegister(); 

        if (freeReg!= null){
            getRightOperand().codeGenExpr(compiler, freeReg);
            compiler.addInstruction(new SUB(freeReg , register));
            //on libere le registre qu on vient d utiliser
            registerController.releaseRegister();
        }else{
            compiler.addInstruction(new PUSH(register));
            //mettre la valeur de l operande de gauche dans le registre register
            getRightOperand().codeGenExpr(compiler, register);
            //mettre l operande de gauche dans R1
            compiler.addInstruction(new POP(Register.R1));
            //on passe maintenant a l addition 
            compiler.addInstruction(new SUB( register, Register.R1));
            //on place le resultat dans register
            compiler.addInstruction(new LOAD(Register.R1, register));

        }
    }

     // added for ARM
    @Override
    protected void codeGenExprARM(DecacCompiler compiler, ARMOperand register)
    {
        // cas float
        if (register instanceof ARMFloatRegister)
        {
            ARMFloatRegister floatReg = (ARMFloatRegister) register;
            ARMFloatRegisterController floatController = compiler.getARMFloatRegisterController();

            // Mark target register as in-use so nested expressions don't modify it
            floatController.markAsUsed(floatReg);

            // mettre la valeur d'operande gauche dans register
            getLeftOperand().codeGenExprARM(compiler, floatReg);

            // on cherche un registre libre
            ARMFloatRegister freeReg = floatController.getFreeRegister();

            // cas registre libre trouve
            if (freeReg!= null)
            {
                getRightOperand().codeGenExprARM(compiler, freeReg);
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VSUB(floatReg, floatReg, freeReg));
                // on n a pas encore besoin du registre, on le libere
                floatController.releaseRegister(freeReg);
            }

            // cas pas de registre libre
            else
            {
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SUB(ARMRegister.getR(13), ARMRegister.getR(13), new ARMImmediateInteger(4)));
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VSTR(floatReg, new fr.ensimag.arm.pseudocode.ARMRegisterOffset(0, ARMRegister.getR(13))));
                getRightOperand().codeGenExprARM(compiler, floatReg);
                // Utiliser S0 comme registre temporaire 
                ARMFloatRegister tempReg = ARMFloatRegister.getS(0);
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(tempReg, floatReg));
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VLDR(floatReg, new fr.ensimag.arm.pseudocode.ARMRegisterOffset(0, ARMRegister.getR(13))));
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.ADD(ARMRegister.getR(13), ARMRegister.getR(13), new ARMImmediateInteger(4)));
                // Soustraction: floatReg = floatReg - tempReg
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VSUB(floatReg, floatReg, tempReg));
            }
            return;
        }

        // cas int
        else
        {
            ARMRegister intReg = (ARMRegister) register;
            ARMRegisterController registerController = compiler.getARMRegisterController();

            // mettre la valeur d'operande gauche dans register
            getLeftOperand().codeGenExprARM(compiler, intReg);

            // on cherche un registre libre
            ARMRegister freeReg = registerController.getFreeRegister();

            // cas registre libre trouve
            if (freeReg!= null)
            {
                getRightOperand().codeGenExprARM(compiler, freeReg);
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SUBS(intReg, intReg, freeReg));
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BVS(new fr.ensimag.arm.pseudocode.Label("arithmetic_overflow")));
                // on n a pas encore besoin du registre, on le libere
                registerController.releaseRegister();
            }

            // cas pas de registre libre
            else
            {
                // je suis la methode du poly
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(intReg));
                getRightOperand().codeGenExprARM(compiler, intReg);
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.R0, intReg)); // on utilise R0 comme registre temporaire
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(intReg));
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SUBS(intReg, intReg, ARMRegister.R0));
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BVS(new fr.ensimag.arm.pseudocode.Label("arithmetic_overflow")));
            }
            
            // Mark that arithmetic with overflow checking is used
            compiler.setUsesArithmetic(true);
        }
    }


    @Override
    protected String getOperatorName() {
        return "-";
    }
    
}
