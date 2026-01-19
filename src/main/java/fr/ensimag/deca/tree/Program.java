package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.HALT;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.TSTO;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WSTR;
import fr.ensimag.ima.pseudocode.Register;


import fr.ensimag.arm.pseudocode.ARMImmediateInteger;
import fr.ensimag.arm.pseudocode.ARMRegister;
import fr.ensimag.arm.pseudocode.ARMFloatRegister;
import fr.ensimag.arm.pseudocode.ARMRegisterOffset;
import fr.ensimag.arm.pseudocode.ARMRegisterIndexed;
import java.util.Arrays;

/**
 * Deca complete program (class definition plus main block)
 *
 * @author gl18
 * @date 01/01/2026
 */
public class Program extends AbstractProgram {
    private static final Logger LOG = Logger.getLogger(Program.class);

    public int SavingRegisters(DecacCompiler compiler , int max){
        compiler.addComment("Sauvegarde des registres");
        for(int i=2 ;i<=max ; i++){
            compiler.addInstruction(new PUSH(Register.getR(i)));
        }
        return max;
    }
    public void RestoringRegisters(DecacCompiler compiler , int max){
        compiler.addComment("Restauration des registres");
        compiler.getRegisterController().setNbrRegister(max);
        for(int i=max ;i>2 ; i--){
            compiler.addInstruction(new POP(Register.getR(i)));
        }
    }
    
    public Program(ListDeclClass classes, AbstractMain main) {
        Validate.notNull(classes);
        Validate.notNull(main);
        this.classes = classes;
        this.main = main;
    }
    public ListDeclClass getClasses() {
        return classes;
    }
    public AbstractMain getMain() {
        return main;
    }
    private ListDeclClass classes;
    private AbstractMain main;

    @Override
    public void verifyProgram(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify program: start");
        this.getClasses().verifyListClass(compiler);
        this.getClasses().verifyListClassMembers(compiler);
        this.getClasses().verifyListClassBody(compiler);
        this.getMain().verifyMain3(compiler);
        // LOG.debug("verify program: end");
    }

    @Override
    public void codeGenProgram(DecacCompiler compiler) {
        // A FAIRE: compléter ce squelette très rudimentaire de code

        //Premiere passe 
        //partie principale
        int d1 ;//pour la taille max de la pille de tout le programme 
        int d2 ;//tables des methodes + variables globales
        compiler.addInstruction(new TSTO(200));

        //added for ARM
        if (compiler.getCompilerOptions().getArmTarget()) 
        {
            codeGenProgramARM(compiler);
            return;
        }

        //teste TSTO avec le nombre de variables globales
        int k = main.getNbVariables();
        compiler.addInstruction(new TSTO(k));

        //BOV pile_pleine
        compiler.addInstruction(new BOV(new Label("pile_pleine")));
        //ADDSP : table des methodes + variables Globales
        compiler.addInstruction(new ADDSP(10));

                    //on reserve un espace memoire pour la classe object 
        compiler.setOffsetVtable(3);

            //code de la construction de la table des methodes de chaque classe
        compiler.addComment("code de la construction de la table de methode de chaque classe");
        classes.codeGenVtable(compiler);
        
            //code du programme principale declarations et instruction
        compiler.addComment("code du programme principale declaration et instructions");
        main.codeGenMain(compiler);
   
        //Halt
        compiler.addInstruction(new HALT());
            //message d erreur
        compiler.addLabel(new Label("pile_pleine"));
        compiler.addComment("Error: stack overflow");
        compiler.addInstruction(new WSTR("pile pleine"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());
        //division par zero
        compiler.addLabel(new Label("div_by_zero"));
        compiler.addComment("Error: division by zero");
        compiler.addInstruction(new WSTR("division par zero"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());
        //modulo par zero
        compiler.addLabel(new Label("modul_by_zero"));
        compiler.addComment("Error: modulo by zero");
        compiler.addInstruction(new WSTR("modulo  zero"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());

        //Deuixieme Passe
        //pour chaque classe
        for(AbstractDeclClass c : classes.getList() ){
            //code de l initialisation des champs
            int d3;//taille max de la pile du bloc
            compiler.addInstruction(new TSTO(100));
            compiler.addInstruction(new BOV(new Label("pile_pleine")));
                //code de la sauvegarde des registres 
            int max = compiler.getRegisterController().getMaxUsedRegister();
            SavingRegisters(compiler, max);
            compiler.getRegisterController().reset();


                //code de l initialisation des champs
            compiler.addLabel(new Label("init" + "nom_de_la_classe"));
            c.codeGenDeclClass(compiler); 

                //code de la restauration des registres
            RestoringRegisters(compiler, max);


            //code des methodes
            for(AbstractDeclMethod method : c.getMethods().getList()){
                method.codeGenDeclMethod(compiler , c.getClassName().getClassDefinition());
            }



        }
            
    }


    //added for ARM
    public void codeGenProgramARM(DecacCompiler compiler) 
    {
        compiler.addARMLine(".text");
        compiler.addARMLine(".global main");
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("main"));

        compiler.addARMComment("ARM Main program");

        int nbVars = main.getNbVariables();
        
        // Save position for prologue insertion
        int prologuePosition = compiler.getARMProgramSize();
        
        main.codeGenMainARM(compiler);

        // Check which registers were actually used
        int maxUsed = compiler.getARMRegisterController().getMaxUsedRegister();
        
        // Calculate how many registers will be pushed (R4 to maxUsed)
        int numPushedRegs = (maxUsed >= 4) ? (maxUsed - 4 + 1) : 0;
        int pushedBytes = numPushedRegs * 4;
        
        int stackSpace = nbVars * 4;
        
        // Total stack change must be 8-byte aligned (AAPCS requirement)
        int totalStackChange = pushedBytes + stackSpace;
        if (totalStackChange > 0) 
        {
            int alignedTotal = ((totalStackChange + 7) / 8) * 8;
            stackSpace = alignedTotal - pushedBytes;
        }
        
        // Branch to skip error handlers
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(new fr.ensimag.arm.pseudocode.Label("end_main")));
        
        // Generic error exit handler - used by all error types
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("error_exit"));
        compiler.addARMComment("Generic error handler - cleanup and exit with code 1");
        
        // Restore stack and registers before exiting
        if (stackSpace > 0)
        {
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.ADD(
                ARMRegister.SP, ARMRegister.SP, new ARMImmediateInteger(stackSpace)));
        }
        if (maxUsed >= 4) 
        {
            for (int i = maxUsed; i >= 4; i--) 
            {
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(
                    ARMRegister.getR(i)));
            }
        }
        
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(0), new ARMImmediateInteger(1)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(7), new ARMImmediateInteger(1))); // syscall: exit
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SWI(new ARMImmediateInteger(0)));
        
        // Specific error labels that jump to generic handler
        if (compiler.getUsesDivision()) 
        {
            compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("div_by_zero"));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(new fr.ensimag.arm.pseudocode.Label("error_exit")));
        }
        
        if (compiler.getUsesModulo()) 
        {
            compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("modul_by_zero"));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(new fr.ensimag.arm.pseudocode.Label("error_exit")));
        }
        
        if (compiler.getUsesArithmetic()) 
        {
            compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("arithmetic_overflow"));
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.B(new fr.ensimag.arm.pseudocode.Label("error_exit")));
        }
        
        // Normal exit path
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("end_main"));
        
        if (stackSpace > 0)
        {
            compiler.addARMComment("Restoring stack pointer");
            compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.ADD(
                ARMRegister.SP, ARMRegister.SP, new ARMImmediateInteger(stackSpace)));
        }

        if (maxUsed >= 4) 
        {
            compiler.addARMComment("Restoring callee-saved registers (R4-R" + maxUsed + ")");
            for (int i = maxUsed; i >= 4; i--) 
            {
                compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(
                    ARMRegister.getR(i)));
            }
        }
        
        // Exit with success code 0
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(0), new ARMImmediateInteger(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(7), new ARMImmediateInteger(1)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.SWI(new ARMImmediateInteger(0)));
        
        // Only emit helper functions if println was used
        if (compiler.usesPrint)
        {
        // Helper function: print_int (prints value in R0 using printf)
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("print_int"));
        compiler.addARMComment("Call printf with format \"%d\"");
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(ARMRegister.LR));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(1), ARMRegister.getR(0))); // value to R1
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(ARMRegister.getR(0), new fr.ensimag.arm.pseudocode.ARMLabelOperand("fmt_int"))); // format string to R0
        compiler.addARMLine("    bl printf");
        // Flush stdout to ensure immediate output (fflush(NULL) flushes all streams)
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(0), new ARMImmediateInteger(0)));
        compiler.addARMLine("    bl fflush");
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(ARMRegister.LR));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BX(ARMRegister.LR));
        
        // Helper function: print_float (prints value in S0 using printf)
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("print_float"));
        compiler.addARMComment("Call printf with format \"%.2f\" - convert to double and pass in R1:R2");
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(ARMRegister.LR));
        // Convert S0 (float32) to D0 (float64/double)
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VCVT_F64_F32(ARMFloatRegister.getD(0), ARMFloatRegister.getS(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.VMOV(ARMRegister.getR(1), ARMRegister.getR(2), ARMFloatRegister.getD(0)));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(ARMRegister.getR(0), new fr.ensimag.arm.pseudocode.ARMLabelOperand("fmt_float"))); // format string
        compiler.addARMLine("    bl printf");
        // Flush stdout to ensure immediate output (fflush(NULL) flushes all streams)
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(0), new ARMImmediateInteger(0)));
        compiler.addARMLine("    bl fflush");
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(ARMRegister.LR));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BX(ARMRegister.LR));
        
        // Helper function: print_newline
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("print_newline"));
        compiler.addARMComment("Call printf with newline");
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.PUSH(ARMRegister.LR));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.LDR(ARMRegister.getR(0), new fr.ensimag.arm.pseudocode.ARMLabelOperand("fmt_newline")));
        compiler.addARMLine("    bl printf");
        // Flush stdout to ensure immediate output (fflush(NULL) flushes all streams)
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.MOV(ARMRegister.getR(0), new ARMImmediateInteger(0)));
        compiler.addARMLine("    bl fflush");
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.POP(ARMRegister.LR));
        compiler.addARMInstruction(new fr.ensimag.arm.pseudocode.instructions.BX(ARMRegister.LR));
        
        // Data section - format strings for printf
        compiler.addARMLine(".data");
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("fmt_int"));
        compiler.addARMLine(".asciz \"%d\"");
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("fmt_float"));
        compiler.addARMLine(".asciz \"%.2f\"");
        compiler.addARMLabel(new fr.ensimag.arm.pseudocode.Label("fmt_newline"));
        compiler.addARMLine(".asciz \"\\n\"");
        
        // Add .note.GNU-stack section to suppress executable stack warning
        compiler.addARMLine(".section .note.GNU-stack,\"\",%progbits");
        }


        compiler.addARMComment("End of ARM Main program");
        
        // Insert prologue at saved position (after main: label)
        if (stackSpace > 0) 
        {
            compiler.insertARMInstructionAt(prologuePosition, new fr.ensimag.arm.pseudocode.instructions.SUB(
                ARMRegister.SP, ARMRegister.SP, new ARMImmediateInteger(stackSpace)));
        }

        if (maxUsed >= 4) 
        {
            for (int i = maxUsed; i >= 4; i--) 
            {
                compiler.insertARMInstructionAt(prologuePosition, new fr.ensimag.arm.pseudocode.instructions.PUSH(
                    ARMRegister.getR(i)));
            }
            compiler.insertARMCommentAt(prologuePosition, "Saving callee-saved registers (R4-R" + maxUsed + ")");
        }
        
        // Prepend data section at the very beginning if needed
        if (!compiler.getDataSection().isEmpty() || compiler.usesPrint)
        {
            compiler.prependARMDirective(compiler.getDataSection());
            compiler.prependARMDirective(".data");
        }
    }


    @Override
    public void decompile(IndentPrintStream s) {
        getClasses().decompile(s);
        getMain().decompile(s);
    }
    
    @Override
    protected void iterChildren(TreeFunction f) {
        classes.iter(f);
        main.iter(f);
    }
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        classes.prettyPrint(s, prefix, false);
        main.prettyPrint(s, prefix, true);
    }
}
