package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;;

public class MethodBody extends AbstractMethodBody {
    
    private ListDeclVar declVariables;
    private ListInst insts;
    
    public MethodBody(ListDeclVar declVariables,
            ListInst insts) {
        Validate.notNull(declVariables);
        Validate.notNull(insts);
        this.declVariables = declVariables;
        this.insts = insts;
    }

    public int getNbrVariables(){
        return this.declVariables.size();
    }

    public ListDeclVar getVarList(){
        return this.declVariables;
    }

    @Override    
    protected void verifyMethodBody3(DecacCompiler compiler,
        EnvironmentExp envParams, ClassDefinition currentClass, Type returnType
    ) throws ContextualError{

        this.declVariables.verifyListDeclVariable3(compiler, envParams, currentClass);
        this.insts.verifyListInst3(compiler, envParams, currentClass, returnType);
        
    }

    @Override
    protected void codeGenMethodBody(DecacCompiler compiler ){
        //on set l addresse de chaque variable pour bien 
        //aller recuperer vers les LB positifs
        int index =1;
        for(AbstractDeclVar var : declVariables.getList()){
            DAddr var_addr= new RegisterOffset(index, Register.LB);
            var.getVarName().getVariableDefinition().setOperand(var_addr);
            index++;
        }
        //on commence maintenant l ecriture de la methode 
        declVariables.codeGenListDeclVar(compiler);
        insts.codeGenListInst(compiler);
    }

    // added for ARM
    @Override
    protected void codeGenMethodBodyARM(DecacCompiler compiler) 
    {
        // Generate variable declarations
        declVariables.codeGenListDeclVarARM(compiler);
        
        // Generate instructions
        insts.codeGenListInstARM(compiler);
    }

     @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        declVariables.prettyPrint(s, prefix, false);
        insts.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        declVariables.iter(f);
        insts.iter(f);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }
}
