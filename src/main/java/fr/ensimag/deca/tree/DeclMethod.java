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
    protected void codeGenDeclMethod(DecacCompiler compiler){};

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        throw new UnsupportedOperationException("Not yet supported");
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
