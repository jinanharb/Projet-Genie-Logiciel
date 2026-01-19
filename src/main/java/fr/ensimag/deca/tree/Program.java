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
