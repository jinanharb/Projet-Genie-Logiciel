package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.RegisterController;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.REM;
// added for ARM
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.deca.codegen.ARMRegisterController;

/**
 *
 * @author gl18
 * @date 01/01/2026
 */
public class Modulo extends AbstractOpArith {

    public Modulo(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
                Type type1 = this.getLeftOperand().verifyExpr3(compiler, localEnv, currentClass);
                Type type2 = this.getRightOperand().verifyExpr3(compiler, localEnv, currentClass);        
                if (type2.isInt() && type1.isInt()){
                    this.setType(type1);
                    return this.getType();
                }
                
                throw new ContextualError("Les deux opérandes doivent être des entiers", this.getLocation());
            
    }


    @Override
    protected String getOperatorName() {
        return "%";
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register){

        Label labeldivbyzero=new Label("modul_by_zero");
        //on cree le champs controlleur de registre
        RegisterController registerController = compiler.getRegisterController();

        // mettre la valeur d'operande gauche dans register
        getLeftOperand().codeGenExpr(compiler, register);

        //pour l operande de droite on cherche un registre libre
        GPRegister freeReg = registerController.getFreeRegister(); 

        if (freeReg!= null){
            getRightOperand().codeGenExpr(compiler, freeReg);
            compiler.addInstruction(new REM(freeReg , register));
            compiler.addInstruction(new BOV(labeldivbyzero));
            //on libere le registre qu on vient d utiliser
            registerController.releaseRegister();
        }else{
            compiler.addInstruction(new PUSH(register));
            //mettre la valeur de l operande de droite dans le registre register
            getRightOperand().codeGenExpr(compiler, register);
            //mettre l operande de gauche dans R1
            compiler.addInstruction(new POP(Register.R1));
            //on passe maintenant a la multiplication 
            compiler.addInstruction(new REM( register , Register.R1));
            compiler.addInstruction(new BOV(labeldivbyzero));
            //placer le resultat dans register
            compiler.addInstruction(new LOAD(Register.R1, register));         
        }
    }

    //added for ARM
    @Override
    protected void codeGenExprARM(DecacCompiler compiler, fr.ensimag.arm.pseudocode.ARMOperand register) 
    {     
        // Modulo only works on integers (verified in verifyExpr3)
        // ARM doesn't have modulo instruction, compute: a % b = a - (a/b)*b

        ARMRegister intReg = (ARMRegister) register;
        ARMRegisterController registerController = compiler.getARMRegisterController();
        
        getLeftOperand().codeGenExprARM(compiler, intReg);
        
        ARMRegister freeReg = registerController.getFreeRegister();
        
        if (freeReg != null) 
        {
            // Evaluate divisor into free register
            getRightOperand().codeGenExprARM(compiler, freeReg);
            
            // Check for modulo by zero
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP(freeReg, new fr.ensimag.arm.pseudocode.ARMImmediateInteger(0)));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BEQ(new fr.ensimag.arm.pseudocode.Label("modul_by_zero")));
            
            // Save dividend in R1 temporarily 
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(fr.ensimag.arm.pseudocode.ARMRegister.R1));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(fr.ensimag.arm.pseudocode.ARMRegister.R1, intReg));
            
            // Compute a % b = a - (a/b)*b
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SDIV(intReg, fr.ensimag.arm.pseudocode.ARMRegister.R1, freeReg));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MUL(intReg, intReg, freeReg));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SUB(intReg, fr.ensimag.arm.pseudocode.ARMRegister.R1, intReg));
        
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(fr.ensimag.arm.pseudocode.ARMRegister.R1));
            registerController.releaseRegister();
        }
        else 
        {
            // No free register, use stack
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(intReg));
            
            getRightOperand().codeGenExprARM(compiler, intReg);
            
            // Check for modulo by zero
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.CMP(intReg, new fr.ensimag.arm.pseudocode.ARMImmediateInteger(0)));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BEQ(new fr.ensimag.arm.pseudocode.Label("modul_by_zero")));
            
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(fr.ensimag.arm.pseudocode.ARMRegister.R0, intReg));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(intReg));
            
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(fr.ensimag.arm.pseudocode.ARMRegister.R4));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(fr.ensimag.arm.pseudocode.ARMRegister.R4, intReg));
        
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SDIV(intReg, intReg, fr.ensimag.arm.pseudocode.ARMRegister.R0));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MUL(intReg, intReg, fr.ensimag.arm.pseudocode.ARMRegister.R0));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SUB(intReg, fr.ensimag.arm.pseudocode.ARMRegister.R4, intReg));
        
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(fr.ensimag.arm.pseudocode.ARMRegister.R4));
        }
    
        // Mark that modulo is used (for error handling)
        compiler.setUsesModulo(true);
    }

}
