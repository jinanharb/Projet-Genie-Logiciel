package fr.ensimag.deca.tree;

import java.util.Iterator;

import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

public class ListDeclField extends TreeList<AbstractDeclField> {
    private static final Logger LOG = Logger.getLogger(ListDeclField.class);
    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclField c : getList()) {
            c.decompile(s);
            s.println();
        }
    }


    /**
     * Pass 2 of [SyntaxeContextuelle]
     */
    void verifyListDeclField2(DecacCompiler compiler, ClassDefinition superClass, ClassDefinition currentClass) throws ContextualError {
        LOG.debug("verify listDeclField: start");
        Iterator<AbstractDeclField> fields = this.iterator();
        while (fields.hasNext()){
            fields.next().verifyDeclField2(compiler, superClass, currentClass);
        }
        // LOG.debug("verify listClass: end");
    }

    /**
     * Pass 3 of [SyntaxeContextuelle]
     */
    void verifyListDeclField3(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        LOG.debug("verify listDeclField: start");
        Iterator<AbstractDeclField> fields = this.iterator();
        while (fields.hasNext()){
            fields.next().verifyDeclField3(compiler, localEnv, currentClass);
        }
        // LOG.debug("verify listClass: end");
    }

    /**
     * Genere le code pour la liste des déclarations de champs.
     */
    public void codeGenListDeclField(DecacCompiler compiler) {
        for (AbstractDeclField f : getList()) {
            f.codeGenDeclField(compiler);
        }
    }
}

