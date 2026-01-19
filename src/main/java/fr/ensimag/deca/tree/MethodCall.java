package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.tools.IndentPrintStream;

public class MethodCall extends AbstractExpr {
    private AbstractExpr objet;
    private AbstractIdentifier methodName;
    private ListExpr arguments;


    public MethodCall(AbstractExpr objet, AbstractIdentifier methodName, ListExpr arguments){
        this.objet = objet;
        this.methodName = methodName;
        this.arguments = arguments;
    }

    @Override 
    public Type verifyExpr3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError{
                Type typeClass2 = this.objet.verifyExpr3(compiler, localEnv, currentClass);
                if (!typeClass2.isClass()){
                    throw new ContextualError("L'objet n'est pas une classe", this.getLocation());
                }

                ClassDefinition class2 = ((ClassType) typeClass2).getDefinition();
                ExpDefinition methodDefExp = class2.getMembers().get(methodName.getName());
                if (methodDefExp == null || !methodDefExp.isMethod()){
                    throw new ContextualError("La methode " + methodName.getName()+ " n'est pas definie",
                this.getLocation());
                }

                MethodDefinition methodDef = methodDefExp.asMethodDefinition("Erreur dans la definition de la methode", this.getLocation());

                Signature sig = methodDef.getSignature(); 
                if (arguments.size() != sig.size()){
                    throw new ContextualError("Nombre d'arguments incorrect", this.getLocation());
                }
                for (int i = 0; i < arguments.size(); i++ ){
                    AbstractExpr arg = arguments.getList().get(i);
                    Type argType = arg.verifyExpr3(compiler, localEnv, currentClass);
                    Type paramType = sig.paramNumber(i);

                    boolean compatible = false;
                    if (paramType.isFloat() && argType.isInt()){
                        compatible = true;
                    } else if (argType.isClass() && paramType.isClass()){
                        compatible = ((ClassType) argType).isSubClassOf((ClassType) paramType);

                    } else if (argType.sameType(paramType)){
                        compatible = true;
                    } else if (argType.isNull() && paramType.isClass()){
                        compatible = true;
                    }

                    if (!compatible){
                        throw new ContextualError("Le type " + argType + " de l'argument " + i + "est incompatible avec" + paramType,
                            this.getLocation());
                    }
                }

                this.setType(methodDef.getType());
                return methodDef.getType();
            }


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
