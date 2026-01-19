package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.VariableDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;
import fr.ensimag.deca.tree.NoInitialization;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMRegisterOffset;
import fr.ensimag.arm.pseudocode.ARMOperand;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;


/**
 * @author gl18
 * @date 01/01/2026
 */
public class DeclVar extends AbstractDeclVar {

    
    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    final private AbstractInitialization initialization;

    public DeclVar(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        this.type = type;
        this.varName = varName;
        this.initialization = initialization;
    }

    public AbstractIdentifier getVarName(){
        return varName;
    }

    @Override
    protected void verifyDeclVar3(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
                Type typeReturn = this.type.verifyType3(compiler);
                //Ajouter la condition typereturn != void
                if (typeReturn.isVoid()){
                    throw new ContextualError("La variable " + varName.getName() + " ne peut pas être de type void", this.getLocation());
                }
                Symbol nameReturn = compiler.createSymbol(this.varName.getName().getName());
                this.initialization.verifyInitialization3(compiler,typeReturn,localEnv,currentClass);
                //Ajouter la definition name -> (var,type) à localEnv 
                ExpDefinition def = new VariableDefinition(typeReturn, this.getLocation());
                try {
                    localEnv.declare(nameReturn, def);
                } catch (EnvironmentExp.DoubleDefException doubleDef) {
                    throw new ContextualError("La variable " + nameReturn +" est déja déclarée", this.getLocation());
                }
                varName.setDefinition(def);
    }

    @Override
    protected void codeGenDeclVar(DecacCompiler compiler) {
        // Alloue un espace sur la pile dans la zone ADDSP reserve pour les variables gobales
        //doit etre dans k(GB) avec k l ordre d appel de la declaration de variable
        int k= compiler.getOffsetVtable();
        RegisterOffset gbAddr = new RegisterOffset(k, Register.GB);
        if (this.varName.getExpDefinition() != null) {
            this.varName.getVariableDefinition().setOperand(gbAddr);
        }



        // Determine le type déclaré de la variable pour l'initialisation
        fr.ensimag.deca.context.Type declaredType = null;
        try {
            declaredType = this.varName.getVariableDefinition().getType();
        } catch (Exception e) {
            // fallback: leave declaredType en tant que null
        }
        // genere initialisation dans R2 puis range en adresse globale
        initialization.codeGenInit(compiler, Register.R0, declaredType);
        compiler.addInstruction(new STORE(Register.R0, gbAddr));
        compiler.IncOffsetVtable();

    }

    // added for ARM
    protected void codeGenDeclVarARM(DecacCompiler compiler) 
    {
        // allocating stack space, increments each time to give separate space for each new variable
        int k = compiler.getIncrementglobalVarRank();

        // armv7 32 bit then each variable requires 4 bytes
        int offset = 4 * (k - 1);
        
        // Save the adress of this variable for later
        if (this.varName.getExpDefinition() != null) 
        {
            compiler.setARMVariableOffset(this.varName.getVariableDefinition(), offset);
        }

        // retrieving the variable type
        fr.ensimag.deca.context.Type declaredType = null;
        try 
        {
            declaredType = this.varName.getVariableDefinition().getType();
        } 
        catch (Exception e) 
        {
            // left empty for now
        }
        
        // Store R2 to stack memory location [SP, #offset], ARM instructions need an adress in this format
        ARMRegisterOffset spAddr = new ARMRegisterOffset(offset, ARMRegister.R13);

        // cas float
        if (declaredType != null && declaredType.isFloat())
        {
            // use S1 as scratch for initialization
            ARMFloatRegister floatScratch = ARMFloatRegister.getS(1);

            initialization.codeGenInitARM(compiler, floatScratch, declaredType);

            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VSTR(floatScratch, spAddr));
        }

        // cas int
        else
        {
            // use R2 as scratch for initialization
            initialization.codeGenInitARM(compiler, ARMRegister.getR(2), declaredType);

            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.STR(ARMRegister.getR(2), spAddr));
        }
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        type.decompile(s);
        s.print(" ");
        varName.decompile(s);
        initialization.decompile(s);
        s.print(";");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        type.iter(f);
        varName.iter(f);
        initialization.iter(f);
    }
    
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        varName.prettyPrint(s, prefix, false);
        initialization.prettyPrint(s, prefix, true);
    }
}
