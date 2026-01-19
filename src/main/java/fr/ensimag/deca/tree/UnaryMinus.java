package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.OPP;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;
import fr.ensimag.arm.pseudocode.instructions.RSB;
import fr.ensimag.arm.pseudocode.instructions.VNEG;

/**
 * @author gl18
 * @date 01/01/2026
 */
public class UnaryMinus extends AbstractUnaryExpr {

    public UnaryMinus(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type typeOperand = this.getOperand().verifyExpr3(compiler, localEnv, currentClass);
        if (typeOperand.isInt()||typeOperand.isFloat()){
            this.setType(typeOperand);
            return this.getType();
        }
        throw new ContextualError("L'opérande doit être de type int ou float", this.getLocation());
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register)
    {
        getOperand().codeGenExpr(compiler, register);

        compiler.addInstruction(new OPP(register, register));
    }

    @Override
    protected void codeGenExprARM(DecacCompiler compiler, ARMOperand register) 
    {
        getOperand().codeGenExprARM(compiler, register);

        // Check if it's a float or int register
        if (register instanceof ARMFloatRegister) 
        {
            ARMFloatRegister floatReg = (ARMFloatRegister) register;
            compiler.addARMInstruction(new VNEG(floatReg, floatReg));
        } 
        else 
        {
            ARMRegister intReg = (ARMRegister) register;
            compiler.addARMInstruction(new RSB(intReg, intReg, new ARMImmediateInteger(0)));
        }
    }

    @Override
    protected String getOperatorName() {
        return "-";
    }

}
