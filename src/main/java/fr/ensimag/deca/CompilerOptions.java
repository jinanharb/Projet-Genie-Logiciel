package fr.ensimag.deca;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * User-specified options influencing the compilation.
 *
 * @author gl18
 * @date 01/01/2026
 */
public class CompilerOptions {
    public static final int QUIET = 0;
    public static final int INFO  = 1;
    public static final int DEBUG = 2;
    public static final int TRACE = 3;
    public int getDebug() {
        return debug;
    }

    public boolean getParallel() {
        return parallel;
    }


    
    public boolean getDoparser() {
        return Doparser;
    }

    public boolean getPrintBanner() {
        return printBanner;
    }
    public boolean getVerify() {
        return verify;
    }
    public boolean getNoCheck() {
        return noCheck;
    }
    public int getRegisterNumber() {
        return RegisterNumber;
    }
    public boolean getWarning() {
        return warning;
    }
    
    // added for ARM
    public boolean getArmTarget() {
        return armTarget;
    }
    
    public List<File> getSourceFiles() {
        return Collections.unmodifiableList(sourceFiles);
    }

    private int debug = 0;
    private boolean Doparser=false; //pour l option -p creation de l arbre abstrait 
    private boolean parallel = false; // pour l option -P donc la compilation en parrallele
    
    private boolean printBanner = false; //pour l option -b d affichage de la banniere
    private boolean verify; // pour l option -v qui s arrete apres l analyse contextuelle
    private boolean noCheck; //pour l option supprime les test a l execution des point 11.1 et 11.3
    private int RegisterNumber =15 ;// pour l option -rX limite les registres de R0 a R{X-1}
    private boolean warning ; // pour l option -w permet l affichage des warnings 
    // added pour l option -arm generation code ARM au lieu de IMA
    private boolean armTarget = false; 
    private List<File> sourceFiles = new ArrayList<File>(); 

    
    public void parseArgs(String[] args) throws CLIException {
        // A FAIRE : parcourir args pour positionner les options correctement.
        for (String arg : args) {
            switch (arg) {
                case "-b":
                    printBanner = true;
                    break;
                case "-p":
                    Doparser = true;
                    break;
                case "-P":
                    parallel = true;
                    break;
                case "-d":
                    debug ++;
                    break;
                case "-v":
                    verify = true;;
                    break;
                case "-n":
                    noCheck = true;
                    break;
                case "-w":
                    warning = true;
                    break;

                //added for arm
                case "-arm":
                    armTarget = true;
                    break;
                    
                default:
                    if (arg.startsWith("-")) {
                        throw new CLIException("Unknown option: " + arg);
                    } else {
                        sourceFiles.add(new File(arg));
                    }
            }
        }
        //les regles d exclusion d options 
        //l option -p et -v ne peuvent pas etre ecrite ensemble
        if(Doparser && verify){
            throw new CLIException("Options -p and -v are mutually exclusive.");
        }
        //l option -b est ecrite toute seule 
        if(printBanner && (Doparser || parallel || verify || noCheck || warning || debug != 0 || !sourceFiles.isEmpty())){
            throw new CLIException("Option -b must be used alone without any other option.");
        }


        Logger logger = Logger.getRootLogger();
        // map command-line debug option to log4j's level.
        switch (getDebug()) {
        case QUIET: break; // keep default 
        case INFO:
            logger.setLevel(Level.INFO); break;
        case DEBUG:
            logger.setLevel(Level.DEBUG); break;
        case TRACE:
            logger.setLevel(Level.TRACE); break;
        default:
            logger.setLevel(Level.ALL); break;
        }
        logger.info("Application-wide trace level set to " + logger.getLevel());

        boolean assertsEnabled = false;
        assert assertsEnabled = true; // Intentional side effect!!!
        if (assertsEnabled) {
            logger.info("Java assertions enabled");
        } else {
            logger.info("Java assertions disabled");
        }

    }

    protected void displayUsage() {
        throw new UnsupportedOperationException("not yet implemented");
    }
}
