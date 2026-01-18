package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;


/**
 * Method parameter
 *
 * @author gl18
 * @date 15/01/2026
 */
public  abstract class AbstractDeclParam extends Tree{
    
    /**
     * Implements non-terminal "decl_param" of [SyntaxeContextuelle] in pass 2
     * @param compiler contains "env_types" attribute
     */    
        protected abstract Type verifyDeclParam2(DecacCompiler compiler)
            throws ContextualError;

    /**
     * Implements non-terminal "decl_param" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     */    
       protected abstract void verifyDeclParam3(DecacCompiler compiler, EnvironmentExp envParams)
       throws ContextualError;
    /**
     * Genere du code pour la déclaration (alloue et initialise le parametre).
     */
    protected abstract void codeGenDeclParam(DecacCompiler compiler);
    public abstract AbstractIdentifier getParamName();
}
