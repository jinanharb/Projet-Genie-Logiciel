package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.TypeDefinition;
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
        
        // On definit Object comme superclasse si necessaire
        ClassDefinition superDef;
        if (this.superClass == null){
            superDef = objectDef;
            this.superClass = new Identifier(objectType.getName());
        } else {
            TypeDefinition superDefType = compiler.environmentType.defOfType(this.superClass.getName());
            if (superDefType == null){
                throw new ContextualError("La superclasse " + this.superClass.getName() + " n'est pas definie",
                    this.superClass.getLocation());
            }
            ClassType superClassType = superDefType.getType().
            asClassType("La superclasse " + superClass.getName()+ " n'est pas une classe",
             this.superClass.getLocation()); 
            superDef = superClassType.getDefinition();
        }
        this.superClass.setDefinition(superDef);

        // On cree la classe
        Symbol classSymb = compiler.createSymbol(this.className.getName().getName());
        ClassType myclassType = new ClassType(classSymb, this.getLocation(), superDef);
        ClassDefinition classDef = myclassType.getDefinition();

        // On ajoute la classe a l'environnement des types
        compiler.environmentType.declareClass(classSymb, classDef);
        className.setDefinition(classDef);
    }

    @Override
    protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        ClassDefinition currentClass = className.getClassDefinition();
        ClassDefinition superClss = currentClass.getSuperClass();

        this.fields.verifyListDeclField2(compiler, superClss, currentClass);
        this.methods.verifyListDeclMethod2(compiler, superClss);
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        ClassDefinition currentClass = className.getClassDefinition();

        this.fields.verifyListDeclField3(compiler, currentClass);
        this.methods.verifyListDeclMethod3(compiler, currentClass);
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
