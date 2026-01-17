package fr.ensimag.deca.tree;

import java.util.Iterator;

import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

public class ListDeclParam extends TreeList<AbstractDeclParam>  {
    private static final Logger LOG = Logger.getLogger(ListDeclParam.class);
    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclParam c : getList()) {
            c.decompile(s);
            s.println();
        }
    }

    /**
     * Pass 2 of [SyntaxeContextuelle]
     */
    void verifyListDeclParam2(DecacCompiler compiler)
         throws ContextualError {
        LOG.debug("verify listDeclParam: start");
        Iterator<AbstractDeclParam> params = this.iterator();
        while (params.hasNext()){
            params.next().verifyDeclParam2(compiler);
        }
        // LOG.debug("verify listDeclParam: end");
    }

    /**
     * Pass 3 of [SyntaxeContextuelle]
     */
    void verifyListDeclParam3(DecacCompiler compiler, EnvironmentExp envParams) 
        throws ContextualError {
        LOG.debug("verify listDeclParam: start");
        Iterator<AbstractDeclParam> params = this.iterator();
        while (params.hasNext()){
            params.next().verifyDeclParam3(compiler, envParams);
        }
        // LOG.debug("verify listDeclParam: end");
    }
}
