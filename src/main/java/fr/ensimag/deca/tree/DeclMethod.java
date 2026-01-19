package fr.ensimag.deca.tree;



import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.RTS;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;
import fr.ensimag.ima.pseudocode.instructions.TSTO;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WSTR;



public class DeclMethod extends AbstractDeclMethod {
    
    private AbstractIdentifier typeReturn;
    private AbstractIdentifier methodName;
    private ListDeclParam declParams;
    private AbstractMethodBody methodBody;
    private EnvironmentExp envParams;
    private Signature signature;


    public DeclMethod(AbstractIdentifier typeReturn,
        AbstractIdentifier methodName,
        ListDeclParam declParams,
        AbstractMethodBody methodBody){
            this.typeReturn = typeReturn;
            this.declParams = declParams;
            this.methodName = methodName;
            this.methodBody = methodBody;
        }

    @Override
    protected void verifyDeclMethod2(DecacCompiler compiler,
         ClassDefinition superClass, ClassDefinition currentClass)
        throws ContextualError{
        Type typeOfReturn = this.typeReturn.verifyType3(compiler);
        Symbol nameReturn = compiler.createSymbol(this.methodName.getName().getName());

        signature = new Signature();
        for (AbstractDeclParam param : declParams.getList()){
            Type paramType = param.verifyDeclParam2(compiler);
            signature.add(paramType);        
         }

        ExpDefinition superDef = superClass.getMembers().get(methodName.getName());
            if (superDef != null){

                MethodDefinition superMethod = superDef.asMethodDefinition("Redefinition d'un champ en methode",
                methodName.getLocation());
                
                if (!signature.sameSignature(superMethod.getSignature())){
                    throw new ContextualError("La methode redefinie " + methodName.getName() + " n'a pas la meme signature que la methode heritee", 
                    methodName.getLocation());
                }

                Type superReturnType = superMethod.getType();

                boolean compatible;
                if(typeOfReturn.isClass() && superReturnType.isClass()){
                    compatible = ((ClassType) typeOfReturn).isSubClassOf((ClassType) superReturnType);
                } else {
                    compatible = typeOfReturn.sameType(superReturnType);
                }

                if (!compatible){
                    throw new ContextualError("Le type de retour de la methode " + methodName.getName() +
                    " est incompatible avec celui de la methode heritee", this.getLocation());
                }
            }
            int methodIndex = currentClass.getNumberOfMethods();
            currentClass.incNumberOfMethods();

            MethodDefinition methodDef = new MethodDefinition(typeOfReturn, this.getLocation(), signature, methodIndex);
            
            try {
                currentClass.getMembers().declare(methodName.getName(), methodDef);
            }catch (EnvironmentExp.DoubleDefException doubleDef){
                throw new ContextualError(
                    "La methode " + methodName.getName() + " est deja definie dans cette classe", this.getLocation());
            }
            methodName.setDefinition(methodDef);
        }
    
    @Override 
    protected void verifyDeclMethod3(DecacCompiler compiler,
     ClassDefinition currentClass)
    throws ContextualError{
        envParams = new EnvironmentExp(null);
        Type typeOfReturn = this.typeReturn.verifyType3(compiler);
        declParams.verifyListDeclParam3(compiler, envParams);
        methodBody.verifyMethodBody3(compiler, envParams, currentClass, typeOfReturn);
    }
    
    @Override
    protected void codeGenDeclMethod(DecacCompiler compiler , ClassDefinition ParentClass){

        //preparation de methodBody set les addresses des parametres de la method
        int index = -3 ; 
        for(AbstractDeclParam param : declParams.getList()){
            DAddr param_addr= new RegisterOffset(index, Register.LB);
            param.getParamName().getExpDefinition().setOperand(param_addr);
            index -- ;
        }
        //on cree d abord le label de la method
            //code.nom_de_la_classe.nom_de_la_methode
        String class_name= ParentClass.getType().toString(); 
        String method_name= methodName.getName().toString() ;
        Label method_label = new Label("code" + "." + class_name + "." + method_name) ;
        //on set le label 
        methodName.getMethodDefinition().setLabel(method_label);

        int d1 ; //taille maximale de la pile
        int d2 = methodBody.getNbrVariables() ; //nombre de variables locales
        int max = compiler.getCompilerOptions().getRegisterNumber();
        compiler.addInstruction(new TSTO(d2 + max + 5));
        compiler.addInstruction(new BOV(new Label("pile_pleine")));
        compiler.addInstruction(new ADDSP(d2));

        //code de la sauvegarde des registres 
        compiler.addComment("Sauvegarde des registres");
        for(int i=2 ;i<=max ; i++){
            compiler.addInstruction(new PUSH(Register.getR(i)));
        }
        compiler.getRegisterController().reset();
        
        //code de la methode
        methodBody.codeGenMethodBody(compiler );

        //message d erreur si on sort d une methode sans passer par un return 
        if(!typeReturn.getType().isVoid()){
            compiler.addComment("Error: sortie de la methode sans return");
            compiler.addInstruction(new WSTR("sortie de la methode sans return"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
        }

        

        //Label de fin de methode
        
        Label fin = new Label("fin" + "."+ class_name + "." + method_name);
        compiler.addLabel(fin);

        //code de la restauration des registres 
        compiler.addComment("Restauration des registres");
        compiler.getRegisterController().setNbrRegister(max);
        for(int i=max ;i>=2 ; i--){
            compiler.addInstruction(new POP(Register.getR(i)));
        }

        //on nettoie un peu 
        compiler.addInstruction(new SUBSP(d2));
        //return 
        compiler.addInstruction(new RTS());



        
        
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        typeReturn.prettyPrint(s, prefix, false);
        methodName.prettyPrint(s, prefix, false);
        declParams.prettyPrint(s, prefix, false);
        methodBody.prettyPrint(s, prefix, true);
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
