package fr.ensimag.deca.tree;

import java.io.PrintStream;
import java.util.HashMap;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.TypeDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.LabelOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
// added for ARM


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


    @Override
    public ListDeclMethod getMethods(){
        return this.methods;
    }
    @Override
    public AbstractIdentifier getClassName(){
        return this.className;
    }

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
            Symbol superSymbol = compiler.createSymbol(this.superClass.getName().getName());
            TypeDefinition superDefType = compiler.environmentType.defOfType(superSymbol);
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

        // Initialize numberOfMethods = parent's count before declaring our own methods
        if (superClss != null && !superClss.getType().getName().getName().equals("Object")) 
        {
            currentClass.setNumberOfMethods(superClss.getNumberOfMethods());
        }

        this.fields.verifyListDeclField2(compiler, superClss, currentClass);
        this.methods.verifyListDeclMethod2(compiler, superClss, currentClass);
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        ClassDefinition currentClass = className.getClassDefinition();

        this.fields.verifyListDeclField3(compiler, currentClass);
        this.methods.verifyListDeclMethod3(compiler, currentClass);
    }

    //generation de la table de methode de la classe
    @Override
    protected void codeGenVtable(DecacCompiler compiler){
        //on recupere l offeset avec lequel on va commence a empiler
        int k = compiler.getOffsetVtable();
        int nbrmethods = className.getClassDefinition().getNumberOfMethods();
        className.getClassDefinition().setVtable(k);

    
        //generation de la table de methode de la table actuelle
        // la classe doit avoir un indice k qui va me permettre de commencer l empilement de la pile
        //on recupere d abord la super classe 
        ClassDefinition superClass = className.getClassDefinition().getSuperClass();
        //on recupere l addresse de la table de methode de la super classe 
        int k_super= superClass.getVtable();
        //stocker l adresse de la vtable de la classe mere dans le dernier GB libre
        compiler.addInstruction(new LEA (new RegisterOffset(k_super , Register.GB), Register.R0) );
        //on stocke l addresse de la Vtable de la superclasse dans la premiere case de la vtable de la classe actuelle 
        compiler.addInstruction(new STORE(Register.R0 ,new RegisterOffset(k , Register.GB)));

        //on remplie la table des methodes maintenant avec les methodes contenue dans la classe 
        //pour cela on va utiliser le dictionnaire environnement exp
        HashMap<Symbol, ExpDefinition> classMembers=className.getClassDefinition().getMembers().AllMembers();
        for ( ExpDefinition exp : classMembers.values()){
            //je recupere l indice de la methode puis je la range dans sa place dans le GB
            if(exp.isMethod()){
                MethodDefinition method = (MethodDefinition)exp;
                int index = method.getIndex();
                int k_bis = k + 1 + index;
                Label label = method.getLabel();
                //on commence l empilement dans la pile
                compiler.addInstruction(new LOAD (new LabelOperand(label), Register.R0) );
                compiler.addInstruction(new STORE(Register.R0 ,new RegisterOffset(k_bis , Register.GB)));
            }
        }
        compiler.setOffsetVtable(k + 1 + nbrmethods);
    }

    //added for ARM
    protected void codeGenVtableARM(DecacCompiler compiler)
    {
        ClassDefinition classDef = className.getClassDefinition();
        String vtableLabel = "vtable_" + className.getName().getName();
        ClassDefinition superClass = classDef.getSuperClass();
        int numberOfMethods = classDef.getNumberOfMethods();

        // creating the vtable label in the data section of ARM assembly
        compiler.addARMLine(vtableLabel + ":");

        if(superClass.getType().getName().getName().equals("Object")) 
        {
            // object class has no parent
            compiler.addARMLine("    .word 0"); 
        }
        else
        {
            // point to parent's vtable
            String parentVtable = "vtable_" + superClass.getType().getName().getName();
            compiler.addARMLine("    .word " + parentVtable);
        }

        // Fill in method addresses (including inherited methods)
        if (numberOfMethods > 0) 
        {
            fr.ensimag.arm.pseudocode.Label[] methodLabels = new fr.ensimag.arm.pseudocode.Label[numberOfMethods];

            HashMap<Symbol, ExpDefinition> allMembers = classDef.getMembers().AllMembers();
            
            for (java.util.Map.Entry<Symbol, ExpDefinition> entry : allMembers.entrySet()) 
            {
                ExpDefinition exp = entry.getValue();
                if (exp.isMethod()) 
                {
                    MethodDefinition methodDef = (MethodDefinition) exp;
                    int index = methodDef.getIndex();
                    Symbol methodSymbol = entry.getKey();
                    
                    if (index < 0) 
                    {
                        continue;
                    }
                    
                    ClassDefinition definingClass = null;
                
                    ClassDefinition parentClass = classDef.getSuperClass();
                    boolean declaredInCurrentClass = true;
                    
                    if (parentClass != null) 
                    {
                        ExpDefinition parentMethodDef = parentClass.getMembers().get(methodSymbol);
                        if (parentMethodDef != null && parentMethodDef == methodDef) 
                        {
                            declaredInCurrentClass = false;
                        }
                    }
                    
                    if (declaredInCurrentClass) 
                    {
                        definingClass = classDef;
                    } else 
                    {
                        ClassDefinition searchClass = parentClass;
                        while (searchClass != null && !searchClass.getType().getName().getName().equals("Object")) {
                            ClassDefinition searchParent = searchClass.getSuperClass();
                            ExpDefinition searchParentMethod = null;
                            if (searchParent != null) 
                            {
                                searchParentMethod = searchParent.getMembers().get(methodSymbol);
                            }
                            
                            ExpDefinition searchMethod = searchClass.getMembers().get(methodSymbol);
                            if (searchMethod != null && (searchParentMethod == null || searchParentMethod != searchMethod)) {
                                definingClass = searchClass;
                                break;
                            }
                            searchClass = searchParent;
                        }
                    }
                    
                    if (definingClass == null) 
                    {
                        continue;  // Shouldn't happen
                    }
                    
                    if (definingClass.getType().getName().getName().equals("Object")) {
                        continue;
                    }
                    
                    if (index >= 0 && index < numberOfMethods) 
                    {
                        String labelName = "code." + definingClass.getType().getName().getName() + "." + methodSymbol.getName();
                        methodLabels[index] = new fr.ensimag.arm.pseudocode.Label(labelName);
                    }
                }
            }

            // Output vtable entries
            for (int i = 0; i < numberOfMethods; i++) 
            {
                if (methodLabels[i] != null) 
                {
                    compiler.addARMLine("    .word " + methodLabels[i].toString());
                }
                else
                {
                    compiler.addARMLine("    .word 0  @ ERROR: missing method at index " + i); 
                }
            }
        }
    }

    @Override
    protected void codeGenDeclClass(DecacCompiler compiler) {
        // Genere vtable pour la classe
        ClassDefinition classDef = className.getClassDefinition();
        Label vtableLabel = new Label("vtable_" + className.getName().getName());
        compiler.addLabel(vtableLabel);
        // TODO: add method pointers
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        className.prettyPrint(s,prefix, false);
        methods.prettyPrint(s, prefix, false);
        fields.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        className.iter(f);
        if (superClass != null) {
            superClass.iter(f);
        }
        fields.iter(f);
        methods.iter(f);
    }

}
