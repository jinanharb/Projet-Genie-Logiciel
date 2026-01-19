package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.ParamDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;

public class DeclParam extends AbstractDeclParam {
    
    final private AbstractIdentifier type;
    final private AbstractIdentifier paramName;

    public DeclParam(AbstractIdentifier type, AbstractIdentifier paramName) {
        Validate.notNull(type);
        Validate.notNull(paramName);
        this.type = type;
        this.paramName = paramName;
    }

    @Override
    public AbstractIdentifier getParamName(){
        return this.paramName;
    }

    @Override
    protected Type verifyDeclParam2(DecacCompiler compiler)
        throws ContextualError{
        Type typeParam = this.type.verifyType3(compiler);
            //Ajouter la condition typereturn != void
            if (typeParam.isVoid()){
                throw new ContextualError("Le parametre " + paramName.getName() + " ne peut pas être de type void", this.getLocation());
            }
        return typeParam;
    }

    @Override  
    protected void verifyDeclParam3(DecacCompiler compiler, EnvironmentExp envParams)
    throws ContextualError{
        Type typeReturn = this.type.verifyType3(compiler);
        Symbol nameReturn = compiler.createSymbol(this.paramName.getName().getName());
        //Ajouter la definition name -> (param,type) à envParams 
        ExpDefinition def = new ParamDefinition(typeReturn, this.getLocation());
        try {
            envParams.declare(nameReturn, def);
        } catch (EnvironmentExp.DoubleDefException doubleDef) {
            throw new ContextualError("Le parametre " + nameReturn +" est déja déclaré", this.getLocation());
        }
        paramName.setDefinition(def);
    }
   

    @Override
    protected void codeGenDeclParam(DecacCompiler compiler){};

     @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        paramName.prettyPrint(s, prefix, false);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("Not yet supported");
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }
}
