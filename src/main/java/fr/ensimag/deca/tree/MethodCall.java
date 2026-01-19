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

import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BSR;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.Label;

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
        objet.prettyPrint(s, prefix, false);
        methodName.prettyPrint(s, prefix, false);
        arguments.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("Not yet supported");
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }


    public ListExpr getArguments(){
        return this.arguments;
    }

    public AbstractExpr getObject(){
        return this.objet;
    }
    public AbstractIdentifier getMethodName(){
        return this.methodName;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler){
        //il s agit d une appel de methode directement quand on ne considere pas la valeur de retour
        //on doit assigner a un registre la gestion des addresses
        GPRegister freeReg= compiler.getRegisterController().getFreeRegister();
        if(freeReg!=null){
            codeGenMethodCall(compiler , freeReg);
            compiler.getRegisterController().releaseRegister();
        }else{
            int max = compiler.getCompilerOptions().getRegisterNumber();
            compiler.addInstruction(new PUSH(Register.getR(max)));
            //on utilise maintenant le registre max 
            codeGenMethodCall(compiler , Register.getR(max));
            //puis on la libere
            compiler.addInstruction(new POP(Register.getR(max)));
        }

    }
    @Override
    protected void codeGenExpr(DecacCompiler compiler , GPRegister register){
        //on appelle methode call
        codeGenMethodCall(compiler, register);
        //le resultat trouve par la method doit etre stocke par convention dans R0
        //on la deplace dans register
        if(!register.equals(Register.R0)){
            compiler.addInstruction(new LOAD(Register.R0 , register));
        }
    }


    protected void codeGenMethodCall(DecacCompiler compiler, GPRegister register) {
        int nbrArg = arguments.getList().size();
        
        // 1. On réserve la place (ADDSP)
        compiler.addInstruction(new ADDSP(nbrArg + 1));

        //on veut  qu on mette l addresse de l objet dans le tas dans le registre 
        objet.codeGenExpr(compiler, register); 
        
        // On range le this en premier
        compiler.addInstruction(new STORE(register, new RegisterOffset(0, Register.SP)));


        compiler.addInstruction(new LOAD(new RegisterOffset(0, Register.SP), register));
        
        //on verifie que le this n est pas null d abord 
        compiler.addInstruction(new CMP(new NullOperand(), register));
        compiler.addInstruction(new BEQ(new Label("dereferencement_nul")));

        // on charge la vtable
        compiler.addInstruction(new LOAD(new RegisterOffset(0, register), register));

        //on va chercher ou se trouve la methode la dans la vtable
        int index = methodName.getMethodDefinition().getIndex();
        compiler.addInstruction(new BSR(new RegisterOffset(index + 1, register)));

        // 5. Nettoyer (SUBSP)
        compiler.addInstruction(new SUBSP(nbrArg + 1));
    }


        

}


