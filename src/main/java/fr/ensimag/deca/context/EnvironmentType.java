package fr.ensimag.deca.context;

import java.util.HashMap;
import java.util.Map;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;

// A FAIRE: étendre cette classe pour traiter la partie "avec objet" de Déca
/**
 * Environment containing types. Initially contains predefined identifiers, more
 * classes can be added with declareClass().
 *
 * @author gl18
 * @date 01/01/2026
 */
public class EnvironmentType {
    public EnvironmentType(DecacCompiler compiler) {
        
        envTypes = new HashMap<Symbol, TypeDefinition>();
        
        Symbol intSymb = compiler.createSymbol("int");
        INT = new IntType(intSymb);
        envTypes.put(intSymb, new TypeDefinition(INT, Location.BUILTIN));

        Symbol floatSymb = compiler.createSymbol("float");
        FLOAT = new FloatType(floatSymb);
        envTypes.put(floatSymb, new TypeDefinition(FLOAT, Location.BUILTIN));

        Symbol voidSymb = compiler.createSymbol("void");
        VOID = new VoidType(voidSymb);
        envTypes.put(voidSymb, new TypeDefinition(VOID, Location.BUILTIN));

        Symbol booleanSymb = compiler.createSymbol("boolean");
        BOOLEAN = new BooleanType(booleanSymb);
        envTypes.put(booleanSymb, new TypeDefinition(BOOLEAN, Location.BUILTIN));

        Symbol stringSymb = compiler.createSymbol("String");
        STRING = new StringType(stringSymb);
        envTypes.put(stringSymb, new TypeDefinition(STRING, Location.BUILTIN));
        // not added to envTypes, it's not visible for the user.
        
        Symbol nullSymb = compiler.createSymbol("null");
        NULL = new NullType(nullSymb);

        Symbol objectSymb = compiler.createSymbol("Object");
        OBJECT = new ClassType(objectSymb, Location.BUILTIN, null);
        ClassDefinition objectDef = OBJECT.getDefinition();

        // Ajout de equals
        Signature sigEquals = new Signature();
        sigEquals.add(OBJECT);
        MethodDefinition equalsDef = new MethodDefinition(BOOLEAN, 
            Location.BUILTIN, sigEquals, 0);
        try {objectDef.getMembers().declare(compiler.createSymbol("equals"), equalsDef);
        } catch (EnvironmentExp.DoubleDefException doubleDef){
            throw new AssertionError("equals est deja defini dans Object", doubleDef);
        }

        
        envTypes.put(objectSymb, objectDef);


    }

    private final Map<Symbol, TypeDefinition> envTypes;

    public TypeDefinition defOfType(Symbol s) {
        return envTypes.get(s);
    }
    

    public void declareClass(Symbol className, ClassDefinition classDef) throws ContextualError{
        if (envTypes.containsKey(className)){
             throw new ContextualError("La classe " + className + " est deja definie", classDef.getLocation());
        }
        envTypes.put(className, classDef);
    }

    public final VoidType    VOID;
    public final IntType     INT;
    public final FloatType   FLOAT;
    public final StringType  STRING;
    public final BooleanType BOOLEAN;
    public final NullType NULL;
    public final ClassType OBJECT;
}
