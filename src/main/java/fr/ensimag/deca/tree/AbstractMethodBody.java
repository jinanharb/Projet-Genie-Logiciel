package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
/**
 * Body of a method
 *
 * @author gl18
 * @date 15/01/2026
 */
public abstract class AbstractMethodBody extends Tree {

    protected abstract void codeGenMethodBody(DecacCompiler compiler);
    
    // added for ARM
    protected abstract void codeGenMethodBodyARM(DecacCompiler compiler);
    
    protected  int getNbrVariables(){
        return 0;
    }

    protected ListDeclVar getVarList(){
        return new ListDeclVar();
    }


    /**
     * Implements non-terminal "method_body" of [SyntaxeContextuelle] in pass 3 
     * @param compiler contains "env_types" attribute
     * @param envParams 
     *   corresponds to the "env_exp_params" attribute     
     * @param currentClass 
     *   corresponds to the "class" attribute (null in the main bloc).
     * @param returnType
     *   corresponds to the "return" attribute 
     */    
    protected abstract void verifyMethodBody3(DecacCompiler compiler, 
        EnvironmentExp envParams, ClassDefinition currentClass, Type returnType
    ) throws ContextualError;
}
