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
import fr.ensimag.deca.tools.SymbolTable.Symbol;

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

// added for ARM
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMImmediateInteger;
import fr.ensimag.arm.pseudocode.ARMRegisterOffset;
import fr.ensimag.arm.pseudocode.ARMRegisterList;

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
                
                // Convert method name to compiler's symbol table
                Symbol methodSymbol = compiler.createSymbol(methodName.getName().getName());
                
                ExpDefinition methodDefExp = class2.getMembers().get(methodSymbol);
                if (methodDefExp == null || !methodDefExp.isMethod()){
                    throw new ContextualError("La methode " + methodName.getName()+ " n'est pas definie",
                this.getLocation());
                }

                MethodDefinition methodDef = methodDefExp.asMethodDefinition("Erreur dans la definition de la methode", this.getLocation());
                methodName.setDefinition(methodDef);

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
        objet.iter(f);
        methodName.iter(f);
        arguments.iter(f);
    }

    @Override
    protected void codeGenInstARM(DecacCompiler compiler) 
    {
        codeGenExprARM(compiler, ARMRegister.R0);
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

    // added for ARM
    @Override
    protected void codeGenExprARM(DecacCompiler compiler, ARMOperand register)
    {
        MethodDefinition methodDef = methodName.getMethodDefinition();
        int numParams = arguments.size();
        int stackParams = Math.max(0, numParams - 3);

        // store values in temporary registers
        ARMRegister[] paramRegs = new ARMRegister[Math.min(numParams, 3)];
        ARMRegister objReg = compiler.getARMRegisterController().getFreeRegister();
        
        if (objReg == null) {
            objReg = ARMRegister.R0;
        }
  
        objet.codeGenExprARM(compiler, objReg);
        
        for (int i = 0; i < Math.min(numParams, 3); i++)
        {
            AbstractExpr arg = arguments.getList().get(i);
            
            // cas float
            if (arg.getType().isFloat()) 
            {
                ARMFloatRegister floatReg = compiler.getARMFloatRegisterController().getFreeRegister();
                if (floatReg == null) 
                {
                    floatReg = ARMFloatRegister.S0; 
                }
                arg.codeGenExprARM(compiler, floatReg);
                
                paramRegs[i] = compiler.getARMRegisterController().getFreeRegister();
                if (paramRegs[i] == null) 
                {
                    ARMRegister[] targetRegs = {ARMRegister.R1, ARMRegister.R2, ARMRegister.R3};
                    paramRegs[i] = targetRegs[i];
                }
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(paramRegs[i], floatReg));
                compiler.getARMFloatRegisterController().releaseRegister(floatReg);
            } else 
            {
                paramRegs[i] = compiler.getARMRegisterController().getFreeRegister();
                
                if (paramRegs[i] == null) 
                {
                    ARMRegister[] targetRegs = {ARMRegister.R1, ARMRegister.R2, ARMRegister.R3};
                    paramRegs[i] = targetRegs[i];
                }
                
                arg.codeGenExprARM(compiler, paramRegs[i]);
            }
        }
        
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(new ARMRegisterList("R1, R2, R3")));

        // Handle stack parameters (if > 3 parameters)
        for (int i = numParams - 1; i >= 3; i--)
        {
            AbstractExpr arg = arguments.getList().get(i);
            
            if (arg.getType().isFloat()) 
            {
                ARMFloatRegister floatReg = compiler.getARMFloatRegisterController().getFreeRegister();
                if (floatReg == null) 
                {
                    floatReg = ARMFloatRegister.S0;
                }
                arg.codeGenExprARM(compiler, floatReg);
            
                ARMRegister tempReg = compiler.getARMRegisterController().getFreeRegister();
                if (tempReg == null) 
                {
                    tempReg = ARMRegister.R4;
                }
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(tempReg, floatReg));
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(new ARMRegisterList(tempReg.toString())));
                compiler.getARMFloatRegisterController().releaseRegister(floatReg);
            } else  
            {
                ARMRegister tempReg = compiler.getARMRegisterController().getFreeRegister();
                
                if (tempReg == null) 
                {
                    tempReg = ARMRegister.R4;
                }
                
                arg.codeGenExprARM(compiler, tempReg);
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(new ARMRegisterList(tempReg.toString())));
            }
        }

        // move parameters to correct registers (R0 = this, R1-R3 = params)
        if(!objReg.equals(ARMRegister.R0))
        {
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.R0, objReg));
        }
        
        ARMRegister[] targetRegs = {ARMRegister.R1, ARMRegister.R2, ARMRegister.R3};
        for (int i = 0; i < paramRegs.length; i++)
        {
            if(paramRegs[i] != null && !paramRegs[i].equals(targetRegs[i]))
            {
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(targetRegs[i], paramRegs[i]));
            }
        }

        // call method
        if(isVirtualCall(methodDef))
        {
            generateVirtualCall(compiler, methodDef);
        }
        else
        {
            generateDirectCall(compiler, methodDef);
        }

        // clean up stack if there were extra args
        if(stackParams>0)
        {
            int stackBytes = stackParams * 4;
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.ADD(ARMRegister.SP, ARMRegister.SP, new ARMImmediateInteger(stackBytes)));
        }

        // restore caller-saved registers (except R0)
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(new ARMRegisterList("R1, R2, R3")));
        
        Type returnType = methodDef.getType();
        if (returnType.isFloat()) 
        {
            // Float return value: R0 contains the float bits
            if (register instanceof ARMFloatRegister) 
            {
                ARMFloatRegister floatReg = (ARMFloatRegister) register;
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(floatReg, ARMRegister.R0));
            } else 
            {
                ARMRegister intReg = (ARMRegister) register;
                if (!intReg.equals(ARMRegister.R0)) 
                {
                    compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(intReg, ARMRegister.R0));
                }
            }
        } else 
        {
            if (!((ARMRegister)register).equals(ARMRegister.R0)) 
            {
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV((ARMRegister)register, ARMRegister.R0));
            }
        }
    }

    // helper functions:

    private boolean isVirtualCall(MethodDefinition methodDef)
    {
        // check if method is in vtable (index>=0) and not final
        return methodDef.getIndex() >= 0;
    }

    private void generateVirtualCall(DecacCompiler compiler, MethodDefinition methodDef)
    {
        ARMRegister vtableReg = ARMRegister.R4; // temp register for vtable

        // load vtable pointer from object (in R0)
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(vtableReg, new ARMRegisterOffset(0, ARMRegister.R0)));

        int methodIndex = methodDef.getIndex();
        int vtableOffset = (methodIndex + 1) * 4; 

        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(vtableReg, new ARMRegisterOffset(vtableOffset, vtableReg)));

        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BLX(vtableReg));
    }

    private void generateDirectCall(DecacCompiler compiler, MethodDefinition methodDef)
    {
        String methodLabelStr = methodDef.getLabel().toString();

        fr.ensimag.arm.pseudocode.Label methodLabel = new fr.ensimag.arm.pseudocode.Label(methodLabelStr);
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BL(methodLabel));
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


