package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
// added for ARM
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMRegisterList;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;

public class Return extends AbstractInst{

    private AbstractExpr rValue;

    public Return(AbstractExpr rValue){
        this.rValue = rValue;
    }

   @Override
   public void verifyInst3(DecacCompiler compiler,
      EnvironmentExp localEnv, ClassDefinition currentClass, 
      Type returnType) throws ContextualError{
            if (returnType.isVoid()){
                throw new ContextualError("Le type de retour ne peut pas etre void", this.getLocation());
            }
            this.rValue.verifyRValue3(compiler, localEnv, currentClass, returnType);
      }

  @Override
   protected void codeGenInst(DecacCompiler compiler){};

   @Override
   protected void codeGenInstARM(DecacCompiler compiler) 
   {
       rValue.codeGenExprARM(compiler, ARMRegister.R0);
   }


   @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        rValue.prettyPrint(s, prefix,true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        rValue.iter(f);
    }

      
}
