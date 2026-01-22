package fr.ensimag.deca.tree;

import java.util.Iterator;

import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;

import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.LabelOperand;

/**
 *
 * @author gl18
 * @date 01/01/2026
 */
public class ListDeclClass extends TreeList<AbstractDeclClass> {
    private static final Logger LOG = Logger.getLogger(ListDeclClass.class);
    
    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclClass c : getList()) {
            c.decompile(s);
            s.println();
        }
    }

    /**
     * Pass 1 of [SyntaxeContextuelle]
     */
    void verifyListClass(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClass: start");
        
        java.util.List<AbstractDeclClass> pending = new java.util.ArrayList<>();
        for (AbstractDeclClass declClass : this.getList()) 
        {
            pending.add(declClass);
        }
        
        int previousSize = pending.size() + 1;
        while (!pending.isEmpty() && pending.size() < previousSize) 
        {
            previousSize = pending.size();
            java.util.List<AbstractDeclClass> stillPending = new java.util.ArrayList<>();
            
            for (AbstractDeclClass declClass : pending) 
            {
                try 
                {
                    declClass.verifyClass(compiler);
                    
                } 
                catch (ContextualError e) 
                {  
                    String msg = e.getMessage().toLowerCase();
                    if (msg.contains("superclasse") && (msg.contains("n'est pas") || msg.contains("est pas")) && msg.contains("definie")) 
                    {
                        stillPending.add(declClass);
                    } 
                    else 
                    {
                        throw e;
                    }
                }
            }
            pending = stillPending;
        }
        
        if (!pending.isEmpty()) 
        {
            pending.get(0).verifyClass(compiler);  
        }
        
        // LOG.debug("verify listClass: end");
    }

    /**
     * Pass 2 of [SyntaxeContextuelle]
     */
    public void verifyListClassMembers(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClass: start");
        Iterator<AbstractDeclClass> clss = this.iterator();
        while (clss.hasNext()){
            clss.next().verifyClassMembers(compiler);
        }
    }
    
    /**
     * Pass 3 of [SyntaxeContextuelle]
     */
    public void verifyListClassBody(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClass: start");
        Iterator<AbstractDeclClass> clss = this.iterator();
        while (clss.hasNext()){
            clss.next().verifyClassBody(compiler);
        }
    }

    protected void codeGenVtable(DecacCompiler compiler){


            //on push en premier la classe OBJET
            //on store null dans 0 gb
            compiler.addInstruction(new LOAD (new NullOperand(), Register.R0));
            compiler.addInstruction(new STORE(Register.R0 , new RegisterOffset(1 , Register.GB)));
            //On met maintenant code.Oject.equals dans 1 GB
            compiler.addInstruction(new LOAD (new LabelOperand(new Label("code.Object.equals")), Register.R0));
            compiler.addInstruction(new STORE(Register.R0 , new RegisterOffset(2 , Register.GB)));

        for(AbstractDeclClass c : getList()){
            c.codeGenVtable(compiler);
        }
    }

    //added for ARM
    protected void codeGenVtableARM(DecacCompiler compiler)
    {
        // emit Object vtable (the root of the inheritance hierarchy) 
        compiler.addARMLine("vtable_Object:");
        compiler.addARMLine("    .word 0");
        compiler.addARMLine("    .word code.Object.equals");  

        // emit vtables for other classes
        for(AbstractDeclClass c : getList())
        {
            c.codeGenVtableARM(compiler);
        }
    }

    /**
     * Genere le code pour la liste des déclarations de classes.
     */
    public void codeGenListClass(DecacCompiler compiler) {
        for (AbstractDeclClass c : getList()) {
            c.codeGenDeclClass(compiler);
        }
    }

}
