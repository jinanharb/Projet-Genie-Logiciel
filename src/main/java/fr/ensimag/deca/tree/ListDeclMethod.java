package fr.ensimag.deca.tree;

import java.util.Iterator;

import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;


public class ListDeclMethod extends TreeList<AbstractDeclMethod>{
    private static final Logger LOG = Logger.getLogger(ListDeclMethod.class);
    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclMethod c : getList()) {
            c.decompile(s);
            s.println();
        }
    }

    /*
     * Pass 2 of [SyntaxeContextuelle]
     */
    void verifyListDeclMethod2(DecacCompiler compiler, ClassDefinition superClass, ClassDefinition currentClass) 
        throws ContextualError {
        LOG.debug("verify listDeclMethod: start");
        Iterator<AbstractDeclMethod> methods = this.iterator();
        while (methods.hasNext()){
            methods.next().verifyDeclMethod2(compiler, superClass, currentClass);
        }
        // LOG.debug("verify listDeclMethod: end");
    }

    /**
     * Pass 3 of [SyntaxeContextuelle]
     */
    void verifyListDeclMethod3(DecacCompiler compiler,ClassDefinition currentClass)
        throws ContextualError {
        LOG.debug("verify listDeclMethod: start");
        Iterator<AbstractDeclMethod> methods = this.iterator();
        while (methods.hasNext()){
            methods.next().verifyDeclMethod3(compiler,currentClass);
        }
        // LOG.debug("verify listDeclMethod: end");
    }
}
