package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;

/**
 * @author gl18
 * @date 01/01/2026
 */
public class Main extends AbstractMain {
    private static final Logger LOG = Logger.getLogger(Main.class);
    
    private ListDeclVar declVariables;
    private ListInst insts;
    public Main(ListDeclVar declVariables,
            ListInst insts) {
        Validate.notNull(declVariables);
        Validate.notNull(insts);
        this.declVariables = declVariables;
        this.insts = insts;
    }


    public int getNbVariables() {
        return declVariables.size();
    }
    @Override
    protected void verifyMain3(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify Main: start");
        // A FAIRE: Appeler méthodes "verify*" de ListDeclVarSet et ListInst.
        // Vous avez le droit de changer le profil fourni pour ces méthodes
        // (mais ce n'est à priori pas nécessaire).
        EnvironmentExp localEnv = new EnvironmentExp(null);
        Type voidReturn = compiler.environmentType.VOID;
        this.declVariables.verifyListDeclVariable3(compiler, localEnv, null);
        this.insts.verifyListInst3(compiler, localEnv, null, voidReturn);
        LOG.debug("verify Main: end");
    }

    @Override
    protected void codeGenMain(DecacCompiler compiler) {
        // A FAIRE  les générations de code pour les déclarations de variables
        compiler.addComment("Declarations of variables:");

        declVariables.codeGenListDeclVar(compiler);
        
        compiler.addComment("Beginning of main instructions:");
        insts.codeGenListInst(compiler);
    }

    // added for ARM

    protected void codeGenMainARM(DecacCompiler compiler) 
    {
        compiler.addARMComment("Start of ARM Main code");

        compiler.addARMComment("Declarations of variables:");
        
        // Assign offsets to main's local variables (starting from offset 0)
        int localVarOffset = 0;
        for (AbstractDeclVar var : declVariables.getList()) 
        {
            compiler.setARMVariableOffset(var.getVarName().getExpDefinition(), localVarOffset);
            localVarOffset += 4;
        }

        declVariables.codeGenListDeclVarARM(compiler);
        compiler.addARMComment("Beginning of main instructions:");
        insts.codeGenListInstARM(compiler);
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        s.println("{");
        s.indent();
        declVariables.decompile(s);
        insts.decompile(s);
        s.unindent();
        s.println("}");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        declVariables.iter(f);
        insts.iter(f);
    }
 
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        declVariables.prettyPrint(s, prefix, false);
        insts.prettyPrint(s, prefix, true);
    }
}
