package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
/**
 * Field declaration
 *
 * @author gl18
 * @date 15/01/2026
 */

public abstract class AbstractDeclField extends Tree{
       /**
     * Implements non-terminal "decl_field" of [SyntaxeContextuelle] in pass 2
     * @param compiler contains "env_types" attribute
     * @param superClass 
     *   corresponds to the "class" attribute (Object by default).    
     * @param currentClass 
     *   corresponds to the "class" attribute (null in the main bloc).
     */    
       protected abstract void verifyDeclField2(DecacCompiler compiler,
        ClassDefinition superClass, ClassDefinition currentClass)
        throws ContextualError;

       /**
     * Implements non-terminal "decl_field" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     *  @param localEnv 
     *   its "parentEnvironment" corresponds to the "env_exp_sup" attribute
     *   in precondition, its "current" dictionary corresponds to 
     *      the "env_exp" attribute
     *   in postcondition, its "current" dictionary corresponds to 
     *      the synthetized attribute
     * @param currentClass 
     *          corresponds to the "class" attribute (null in the main bloc).
     */     
       protected abstract void verifyDeclField3(DecacCompiler compiler,
        EnvironmentExp localEnv, ClassDefinition currentClass)
        throws ContextualError;
/**
 * Genere du code pour la déclaration (alloue et initialise le champ).
 */
protected abstract void codeGenDeclField(DecacCompiler compiler);

}

