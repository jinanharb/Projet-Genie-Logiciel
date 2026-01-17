package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;

/**
 * Declaration of a class (<code>class name extends superClass {members}<code>).
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class DeclClass extends AbstractDeclClass {

    private AbstractIdentifier className;
    private AbstractIdentifier superClass;
    private ListDeclField fields;
    private ListDeclMethod methods;

    public DeclClass(AbstractIdentifier className, AbstractIdentifier superClass, ListDeclField fields, ListDeclMethod methods) {
        this.className = className;
        this.superClass = superClass;
        this.fields = fields;
        this.methods = methods;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }

    @Override
    protected void verifyClass(DecacCompiler compiler) throws ContextualError {
        //On recupere Object
        ClassType objectType = compiler.environmentType.OBJECT;
        ClassDefinition objectDef = objectType.getDefinition();

        // On cree la classe
        Symbol classSymb = compiler.createSymbol(this.className.getName().getName());
        ClassType myclassType = new ClassType(classSymb, this.getLocation(), objectDef);
        ClassDefinition classDef = myclassType.getDefinition();

        // On definit Object comme superclasse
        this.superClass.setDefinition(objectDef);

        // On ajoute la classe a l'environnement des types
        compiler.environmentType.declareClass(classSymb, classDef);
        className.setDefinition(classDef);
    }

    @Override
    protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    protected void codeGenDeclClass(DecacCompiler compiler) {
        // Genere le code pour la déclaration de la classe
        // Pour l'instant génère les champs uniquement
        if (fields != null) {
            fields.codeGenListDeclField(compiler);
        }
        // Methods not implemented yet
    }


    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        throw new UnsupportedOperationException("Not yet supported");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("Not yet supported");
    }

}
