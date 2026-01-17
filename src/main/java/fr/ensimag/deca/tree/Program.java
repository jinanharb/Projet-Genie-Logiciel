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
import fr.ensimag.ima.pseudocode.instructions.TSTO;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WSTR;

/**
 * Deca complete program (class definition plus main block)
 *
 * @author gl18
 * @date 01/01/2026
 */
public class Program extends AbstractProgram {
    private static final Logger LOG = Logger.getLogger(Program.class);
    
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
        this.getMain().verifyMain3(compiler);
        this.getClasses().verifyListClass(compiler);
        // LOG.debug("verify program: end");
    }

    @Override
    public void codeGenProgram(DecacCompiler compiler) {
        // A FAIRE: compléter ce squelette très rudimentaire de code

        // Genere le code pour la déclaration des classes
        classes.codeGenListClass(compiler);

        //teste TSTO avec le nombre de variables globales
        int k = main.getNbVariables();
        compiler.addInstruction(new TSTO(k));
        //BOV pile_pleine
        compiler.addInstruction(new BOV(new Label("pile_pleine")));
        //ADDSp nombre de variables globales
        compiler.addInstruction(new ADDSP(k));
        
        //debut du code du main
        compiler.addComment("Main program");
        main.codeGenMain(compiler);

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
