package fr.ensimag.deca;

import fr.ensimag.deca.context.EnvironmentType;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.LocationException;
import fr.ensimag.ima.pseudocode.AbstractLine;
import fr.ensimag.ima.pseudocode.IMAProgram;
import fr.ensimag.ima.pseudocode.Instruction;
import fr.ensimag.ima.pseudocode.Label;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.log4j.Logger;
import fr.ensimag.deca.codegen.RegisterController;
// added for ARM
import fr.ensimag.arm.pseudocode.ARMProgram;
import fr.ensimag.deca.codegen.ARMRegisterController;
import fr.ensimag.deca.codegen.ARMFloatRegisterController;
import java.util.HashMap;
import java.util.Map;
import fr.ensimag.deca.context.VariableDefinition;
import fr.ensimag.deca.context.ExpDefinition;

/**
 * Decac compiler instance.
 *
 * This class is to be instantiated once per source file to be compiled. It
 * contains the meta-data used for compiling (source file name, compilation
 * options) and the necessary utilities for compilation (symbol tables, abstract
 * representation of target file, ...).
 *
 * It contains several objects specialized for different tasks. Delegate methods
 * are used to simplify the code of the caller (e.g. call
 * compiler.addInstruction() instead of compiler.getProgram().addInstruction()).
 *
 * @author gl18
 * @date 01/01/2026
 */
public class DecacCompiler {
    private static final Logger LOG = Logger.getLogger(DecacCompiler.class);
    

        private int offsetVtable;

    public int getOffsetVtable(){
        return offsetVtable;
    }

    public int IncOffsetVtable(){
        this.offsetVtable+=1;
        return offsetVtable;
    }
    public void setOffsetVtable(int a){
        if(a<0){
            throw new IllegalArgumentException("value must be greater than 0");
        }
        this.offsetVtable=a;
    }
 

    private final RegisterController registerController ;
    // added for ARM
    private final ARMRegisterController armRegisterController;
    private final ARMFloatRegisterController armFloatRegisterController = new ARMFloatRegisterController(31);
    
    // Track if division, modulo is used and if there is overflow
    private boolean usesDivision = false;
    private boolean usesModulo = false;
    private boolean usesArithmetic = false; 

    // Track data section strings for ARM 
    private StringBuilder dataSection = new StringBuilder();
    private int stringLabelCounter = 0;
    public boolean usesPrint = false; // Track if any print function is used
    
    /**
     * Portable newline character.
     */
    private static final String nl = System.getProperty("line.separator", "\n");

    public DecacCompiler(CompilerOptions compilerOptions, File source) {
        super();
        this.compilerOptions = compilerOptions;
        this.source = source;
        this.offsetVtable=2 ;
        this.registerController = new RegisterController(compilerOptions.getRegisterNumber()-1);
        this.armRegisterController = new ARMRegisterController(compilerOptions.getRegisterNumber()-1);
    }

    public RegisterController getRegisterController() 
    {
        return registerController;
    }

    public ARMRegisterController getARMRegisterController() 
    {
        return this.armRegisterController;
    }

    public ARMFloatRegisterController getARMFloatRegisterController() 
    {
        return armFloatRegisterController;
    }
    
    public void setUsesDivision(boolean value) 
    {
        this.usesDivision = value;
    }
    
    public boolean getUsesDivision() 
    {
        return this.usesDivision;
    }
    
    public void setUsesModulo(boolean value) 
    {
        this.usesModulo = value;
    }
    
    public boolean getUsesModulo() 
    {
        return this.usesModulo;
    }
    
    public void setUsesArithmetic(boolean value) 
    {
        this.usesArithmetic = value;
    }
    
    public boolean getUsesArithmetic() 
    {
        return this.usesArithmetic;
    }

    public String addDataString(String str)
    {
        String label = "str_" + (stringLabelCounter++);
        // Remove surrounding quotes if present (StringLiteral.getValue() includes them)
        String cleanStr = str;
        if (cleanStr.startsWith("\"") && cleanStr.endsWith("\"")) {
            cleanStr = cleanStr.substring(1, cleanStr.length() - 1);
        }
        dataSection.append(label).append(": .asciz \"").append(escapeString(cleanStr)).append("\"\n");
        return label;
    }
    
    public void addDataWithLabel(String label, String str)
    {
        dataSection.append(label).append(": .asciz \"").append(escapeString(str)).append("\"\n");
    }

    public String getDataSection()
    {
        return dataSection.toString();
    }   

    private String escapeString(String str)
    {
        return str.replace("\\", "\\\\")
                  .replace("\n", "\\n")
                  .replace("\t", "\\t");
    }

    public void addARMLine(String line)
    {
        armProgram.add(new fr.ensimag.arm.pseudocode.Directive(line));
    }
    
    public void prependARMDirective(String line)
    {
        armProgram.addFirst(new fr.ensimag.arm.pseudocode.Directive(line));
    }
    
    public int getARMProgramSize()
    {
        return armProgram.getSize();
    }
    
    public void insertARMInstructionAt(int position, fr.ensimag.arm.pseudocode.Instruction instruction)
    {
        armProgram.insertAt(position, new fr.ensimag.arm.pseudocode.Line(instruction));
    }
    
    public void insertARMCommentAt(int position, String comment)
    {
        armProgram.insertAt(position, new fr.ensimag.arm.pseudocode.Line(comment));
    }
    
    /**
     * Source file associated with this compiler instance.
     */
    public File getSource() {
        return source;
    }

    /**
     * Compilation options (e.g. when to stop compilation, number of registers
     * to use, ...).
     */
    public CompilerOptions getCompilerOptions() {
        return compilerOptions;
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#add(fr.ensimag.ima.pseudocode.AbstractLine)
     */
    public void add(AbstractLine line) {
        imaProgram.add(line);    
    }

    // added for ARM

    public void addARM(fr.ensimag.arm.pseudocode.AbstractLine line) {
        armProgram.add(line);    
    }

    /**
     * @see fr.ensimag.ima.pseudocode.IMAProgram#addComment(java.lang.String)
     */
    public void addComment(String comment) {
        imaProgram.addComment(comment);
    }

    // added for ARM
    public void addARMComment(String comment) 
    {
        armProgram.addComment(comment);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addLabel(fr.ensimag.ima.pseudocode.Label)
     */
    public void addLabel(Label label) {
        imaProgram.addLabel(label);
    }

    // added for ARM
    public void addARMLabel(fr.ensimag.arm.pseudocode.Label label) 
    {
        armProgram.addLabel(label);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addInstruction(fr.ensimag.ima.pseudocode.Instruction)
     */
    public void addInstruction(Instruction instruction) {
        imaProgram.addInstruction(instruction);
    }

    // added for ARM
    public void addARMInstruction(fr.ensimag.arm.pseudocode.Instruction instruction) {
        armProgram.addARMInstruction(instruction);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addInstruction(fr.ensimag.ima.pseudocode.Instruction,
     * java.lang.String)
     */
    public void addInstruction(Instruction instruction, String comment) {
        imaProgram.addInstruction(instruction, comment);
    }

    // added for ARM
    public void addARMInstruction(fr.ensimag.arm.pseudocode.Instruction instruction, String comment) {
        armProgram.addARMInstruction(instruction, comment);
    }

    //Add ARM instruction at the BEGINNING of the program 
    public void prependARMInstruction(fr.ensimag.arm.pseudocode.Instruction instruction) 
    {
        armProgram.addFirst(instruction);
    }

    //Add ARM instruction at the BEGINNING with comment
    public void prependARMInstruction(fr.ensimag.arm.pseudocode.Instruction instruction, String comment) 
    {
        armProgram.addFirst(instruction, comment);
    }

    //Add ARM comment at the BEGINNING
    public void prependARMComment(String comment) {
        armProgram.addFirst(new fr.ensimag.arm.pseudocode.Line(comment));
    }
    
    /**
     * @see 
     * fr.ensimag.ima.pseudocode.IMAProgram#display()
     */
    public String displayProgram() {
        if (compilerOptions.getArmTarget()) {
            return armProgram.display();
        } else {
            return imaProgram.display();
        }
    }
    
    private final CompilerOptions compilerOptions;
    private final File source;
    /**
     * The main program. Every instruction generated will eventually end up here.
     */
    private final IMAProgram imaProgram = new IMAProgram();
    // added for ARM
    private final ARMProgram armProgram = new ARMProgram();
 

    /** The global environment for types (and the symbolTable) */
    public final SymbolTable symbolTable = new SymbolTable();
    public final EnvironmentType environmentType = new EnvironmentType(this);
    

    public Symbol createSymbol(String name) {
        return symbolTable.create(name);
    }


    private int globalVarRank = 0; // Le compteur k
    // added for ARM - map to store ARM stack offsets for variables and parameters
    private Map<ExpDefinition, Integer> armVariableOffsets = new HashMap<>();
    private Integer armThisOffset = null;  // Offset where 'this' is stored in current method

/**
 pour le codegen afin de placer les variables globales en memoire
 */
    public int getIncrementglobalVarRank() {
        this.globalVarRank += 1;
        return this.globalVarRank ;   
    }
    
    public int getglobalVarRank() {
        return this.globalVarRank ;
        
    }

    // added for ARM: store and retrieve ARM stack offsets
    public void setARMVariableOffset(ExpDefinition expDef, int offset) 
    {
        armVariableOffsets.put(expDef, offset);
    }

    public int getARMVariableOffset(ExpDefinition expDef) {
        Integer offset = armVariableOffsets.get(expDef);
        if (offset == null) {
            throw new DecacInternalError("ARM offset not found for " + expDef.getNature());
        }
        return offset;
    }

    public void setARMThisOffset(Integer offset) {
        armThisOffset = offset;
    }

    public Integer getARMThisOffset() {
        return armThisOffset;
    }


    /**
     * Run the compiler (parse source file, generate code)
     *
     * @return true on error
     */
    public boolean compile() {
        String sourceFile = source.getAbsolutePath();
                String destFile = null;
        // A FAIRE: calculer le nom du fichier .ass à partir du nom du
        // A FAIRE: fichier .deca
        try{
           if(!sourceFile.endsWith(".deca")){
            throw new DecacFatalError("Source File name must end with .deca");
           }
            // Use .s extension for ARM, .ass for IMA
            String extension = getCompilerOptions().getArmTarget() ? ".s" : ".ass";
            destFile = sourceFile.substring(0, sourceFile.length() - 5) + extension;
        } catch(DecacFatalError e){
            System.err.println(e.getMessage());
            return true;
        }

        // A FAIRE: calculer le nom du fichier .ass à partir du nom du
        // A FAIRE: fichier .deca
        PrintStream err = System.err;
        PrintStream out = System.out;
        LOG.debug("Compiling file " + sourceFile + " to assembly file " + destFile);
        try {
            return doCompile(sourceFile, destFile, out, err);
        } catch (LocationException e) {
            e.display(err);
            return true;
        } catch (DecacFatalError e) {
            err.println(e.getMessage());
            return true;
        } catch (StackOverflowError e) {
            LOG.debug("stack overflow", e);
            err.println("Stack overflow while compiling file " + sourceFile + ".");
            return true;
        } catch (Exception e) {
            LOG.fatal("Exception raised while compiling file " + sourceFile
                    + ":", e);
            err.println("Internal compiler error while compiling file " + sourceFile + ", sorry.");
            return true;
        } catch (AssertionError e) {
            LOG.fatal("Assertion failed while compiling file " + sourceFile
                    + ":", e);
            err.println("Internal compiler error while compiling file " + sourceFile + ", sorry.");
            return true;
        }
    }

    /**
     * Internal function that does the job of compiling (i.e. calling lexer,
     * verification and code generation).
     *
     * @param sourceName name of the source (deca) file
     * @param destName name of the destination (assembly) file
     * @param out stream to use for standard output (output of decac -p)
     * @param err stream to use to display compilation errors
     *
     * @return true on error
     */
    private boolean doCompile(String sourceName, String destName,
            PrintStream out, PrintStream err)
            throws DecacFatalError, LocationException {
        AbstractProgram prog = doLexingAndParsing(sourceName, err);

        if (prog == null) {
            LOG.info("Parsing failed");
            return true;
        }
        assert(prog.checkAllLocations());

        //la on va commencer le verify 
        prog.verifyProgram(this);
        assert(prog.checkAllDecorations());

        //si on passe l option -v a decac 
        if(getDoverify()){
            LOG.info("Option -v choisi verification du code");
            return false;
        }



        addComment("start main program");
        prog.codeGenProgram(this);
        addComment("end main program");
        LOG.debug("Generated assembly code:" + nl + displayProgram());
        LOG.info("Output file assembly file is: " + destName);

        FileOutputStream fstream = null;
        try {
            fstream = new FileOutputStream(destName);
        } catch (FileNotFoundException e) {
            throw new DecacFatalError("Failed to open output file: " + e.getLocalizedMessage());
        }

        LOG.info("Writing assembler file ...");

        PrintStream ps = new PrintStream(fstream);
        ps.print(displayProgram());
        LOG.info("Compilation of " + sourceName + " successful.");
        return false;
    }

    /**
     * Build and call the lexer and parser to build the primitive abstract
     * syntax tree.
     *
     * @param sourceName Name of the file to parse
     * @param err Stream to send error messages to
     * @return the abstract syntax tree
     * @throws DecacFatalError When an error prevented opening the source file
     * @throws DecacInternalError When an inconsistency was detected in the
     * compiler.
     * @throws LocationException When a compilation error (incorrect program)
     * occurs.
     */
    protected AbstractProgram doLexingAndParsing(String sourceName, PrintStream err)
            throws DecacFatalError, DecacInternalError {
        DecaLexer lex;
        try {
            lex = new DecaLexer(CharStreams.fromFileName(sourceName));
        } catch (IOException ex) {
            throw new DecacFatalError("Failed to open input file: " + ex.getLocalizedMessage());
        }
        lex.setDecacCompiler(this);
        CommonTokenStream tokens = new CommonTokenStream(lex);
        DecaParser parser = new DecaParser(tokens);
        parser.setDecacCompiler(this);
        return parser.parseProgramAndManageErrors(err);
    }

    private int labelCounter = 0;

    public int getLabelCounter() 
    {
        return labelCounter++;
    }
    
    public boolean getDoverify(){
        return this.compilerOptions.getVerify();
    }

}
