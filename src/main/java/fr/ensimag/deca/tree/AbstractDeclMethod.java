package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
/**
 * Method declaration
 *
 * @author gl18
 * @date 15/01/2026
 */

public abstract class AbstractDeclMethod extends Tree {
     /**
     * Implements non-terminal "decl_method" of [SyntaxeContextuelle] in pass 2
     * @param compiler contains "env_types" attribute      
     * @param superClass 
     *      corresponds to the "super" attribute (Object by default).
     */    
     protected abstract void verifyDeclMethod2(DecacCompiler compiler,
         ClassDefinition superClass, ClassDefinition currentClass)
        throws ContextualError;
    
    /**
     * Implements non-terminal "decl_method" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute    
     * @param currentClass 
     *   corresponds to the "class" attribute (null in the main bloc).
     */    
           protected abstract void verifyDeclMethod3(DecacCompiler compiler, ClassDefinition currentClass)
            throws ContextualError;
    
    /**
     * Genere du code pour la déclaration (alloue et initialise la methode).
     */
    protected  void codeGenDeclMethod(DecacCompiler compiler , ClassDefinition ParentClass){

    }

    protected  void codeGenDeclMethod(DecacCompiler compiler){
        
    }

    // added for ARM
    protected void codeGenDeclMethodARM(DecacCompiler compiler) 
    {
        // Default empty implementation, to beoverridden in DeclMethod
    }

    
}
