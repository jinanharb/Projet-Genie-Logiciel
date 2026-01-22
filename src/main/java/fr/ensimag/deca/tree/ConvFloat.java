package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.instructions.FLOAT;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;


/**
 * Conversion of an int into a float. Used for implicit conversions.
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class ConvFloat extends AbstractUnaryExpr {
    public ConvFloat(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) {
                Type floatType = compiler.environmentType.FLOAT;
                this.setType(floatType);
                return floatType;  
    }


    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        //on code l operande dans le registre
        getOperand().codeGenExpr(compiler, register);
        //on convertit l int en float
        compiler.addInstruction(new FLOAT(register, register));
    }

    // added for ARM
    @Override
    protected void codeGenExprARM(DecacCompiler compiler, ARMOperand register) 
    {
        if (register instanceof ARMFloatRegister) 
        {
            ARMFloatRegister floatReg = (ARMFloatRegister) register;
            
            ARMRegister intReg = compiler.getARMRegisterController().getFreeRegister();
            if (intReg == null) 
            {
                intReg = ARMRegister.getR(0); 
            }
            
            getOperand().codeGenExprARM(compiler, intReg);
            
            // Move int from ARM register to float register (bitwise)
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(floatReg, intReg));
            
            // Convert signed int32 to float32
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VCVT_F32_S32(floatReg, floatReg));
            
            if (intReg != ARMRegister.getR(0)) 
            {
                compiler.getARMRegisterController().releaseRegister();
            }
        } 
        else 
        {
            throw new UnsupportedOperationException("ConvFloat ARM: register must be a float register");
        }
    }

    @Override
    protected String getOperatorName() {
        return "/* conv float */";
    }

}
