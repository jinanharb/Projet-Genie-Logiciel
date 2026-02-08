package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.RegisterController;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;
import fr.ensimag.arm.pseudocode.ARMRegisterOffset;
import fr.ensimag.arm.pseudocode.instructions.STR;
import fr.ensimag.arm.pseudocode.instructions.VSTR;

/**
 * Assignment, i.e. lvalue = expr.
 *
 * @author gl18
 * @date 01/01/2026
 */
public class Assign extends AbstractBinaryExpr {

    @Override
    public AbstractLValue getLeftOperand() {
        // The cast succeeds by construction, as the leftOperand has been set
        // as an AbstractLValue by the constructor.
        return (AbstractLValue)super.getLeftOperand();
    }

    public Assign(AbstractLValue leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }
    
    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {

        //on calcule l operande de droite 
        getRightOperand().codeGenExpr(compiler, register);
        //on stocke la valeur obtenue dans l operande de gauche
        AbstractLValue left = this.getLeftOperand();
        if (left instanceof Identifier) {
            compiler.addInstruction(new STORE(register, ((Identifier) left).getVariableDefinition().getOperand()));
        } else if (left instanceof Selection) {
            Selection sel = (Selection) left;
            RegisterController rc = compiler.getRegisterController();
            GPRegister addrReg = rc.getFreeRegister();
            sel.expr.codeGenExpr(compiler, addrReg);
            FieldDefinition fieldDef = sel.i.getFieldDefinition();
            int offset = fieldDef.getIndex() + 1;
            compiler.addInstruction(new STORE(register, new RegisterOffset(offset, addrReg)));
            rc.releaseRegister();
        } else {
            throw new UnsupportedOperationException("Assignment to " + left.getClass().getSimpleName() + " not implemented");
        }

    }

    // added for ARM
    @Override
    protected void codeGenExprARM(DecacCompiler compiler, ARMOperand register) 
    {
        getRightOperand().codeGenExprARM(compiler, register);
        
        if (this.getLeftOperand() instanceof Identifier) 
        {
            Identifier leftId = (Identifier) this.getLeftOperand();
            int offset = compiler.getARMVariableOffset(leftId.getExpDefinition());
            ARMRegisterOffset memAddr = new ARMRegisterOffset(offset, ARMRegister.SP);
            
            if (register instanceof ARMFloatRegister) 
            {
                ARMFloatRegister floatReg = (ARMFloatRegister) register;
                compiler.addARMInstruction(new VSTR(floatReg, memAddr));
            } else 
            {
                ARMRegister intReg = (ARMRegister) register;
                compiler.addARMInstruction(new STR(intReg, memAddr));
            }
        } 
        else if (this.getLeftOperand() instanceof Selection) 
        {
            Selection leftSel = (Selection) this.getLeftOperand();
            leftSel.codeGenStoreARM(compiler, register);
        }
    }

    // added for ARM
    @Override
    protected void codeGenInstARM(DecacCompiler compiler) 
    {
        // Check if assignment is for float or int type
        if (this.getType().isFloat()) 
        {
            fr.ensimag.arm.pseudocode.ARMFloatRegister floatReg = compiler.getARMFloatRegisterController().getFreeRegister();
            if (floatReg == null) 
            {
                floatReg = fr.ensimag.arm.pseudocode.ARMFloatRegister.getS(1);
            }
            codeGenExprARM(compiler, floatReg);
            compiler.getARMFloatRegisterController().releaseRegister(floatReg);
        } 
        else 
        {
            fr.ensimag.arm.pseudocode.ARMRegister register = compiler.getARMRegisterController().getFreeRegister();
            if (register == null) 
            {
                register = fr.ensimag.arm.pseudocode.ARMRegister.getR(2);
            }
            codeGenExprARM(compiler, register);
            compiler.getARMRegisterController().releaseRegister();
        }
    }

    @Override
    public Type verifyExpr3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type typeL = this.getLeftOperand().verifyExpr3(compiler, localEnv, currentClass);
        this.getRightOperand().verifyRValue3(compiler, localEnv, currentClass, typeL);
        this.setType(typeL);
        return typeL;
    }


    @Override
    protected String getOperatorName() {
        return "=";
    }

}
