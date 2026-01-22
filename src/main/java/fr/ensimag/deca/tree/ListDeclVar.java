package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
//
import java.util.Iterator;
//

/**
 * List of declarations (e.g. int x; float y,z).
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class ListDeclVar extends TreeList<AbstractDeclVar> {

    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public void codeGenListDeclVar(fr.ensimag.deca.DecacCompiler compiler) {
        for (AbstractDeclVar d : getList()) {
            d.codeGenDeclVar(compiler);
        }
    }

    // added for ARM
    public void codeGenListDeclVarARM(DecacCompiler compiler) 
    {
        for (AbstractDeclVar d : getList()) 
        {
            d.codeGenDeclVarARM(compiler);
        }
    }

    /**
     * Implements non-terminal "list_decl_var" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains the "env_types" attribute
     * @param localEnv 
     *   its "parentEnvironment" corresponds to "env_exp_sup" attribute
     *   in precondition, its "current" dictionary corresponds to 
     *      the "env_exp" attribute
     *   in postcondition, its "current" dictionary corresponds to 
     *      the "env_exp_r" attribute
     * @param currentClass 
     *          corresponds to "class" attribute (null in the main bloc).
     */    
    void verifyListDeclVariable3(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
                Iterator<AbstractDeclVar> vars = this.iterator();
                while(vars.hasNext()){
                    vars.next().verifyDeclVar3(compiler, localEnv, currentClass);
                }
    }


}
