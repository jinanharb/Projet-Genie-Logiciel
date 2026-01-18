package fr.ensimag.deca.context;

import java.util.HashMap;

import fr.ensimag.deca.tools.SymbolTable.Symbol;

/**
 * Dictionary associating identifier's ExpDefinition to their names.
 * 
 * This is actually a linked list of dictionaries: each EnvironmentExp has a
 * pointer to a parentEnvironment, corresponding to superblock (eg superclass).
 * 
 * The dictionary at the head of this list thus corresponds to the "current" 
 * block (eg class).
 * 
 * Searching a definition (through method get) is done in the "current" 
 * dictionary and in the parentEnvironment if it fails. 
 * 
 * Insertion (through method declare) is always done in the "current" dictionary.
 * 
 * @author gl18
 * @date 01/01/2026
 */
public class EnvironmentExp {
    // A FAIRE : implémenter la structure de donnée représentant un
    // environnement (association nom -> définition, avec possibilité
    // d'empilement).

    EnvironmentExp parentEnvironment;
    private HashMap<Symbol, ExpDefinition> current;
    
    public EnvironmentExp(EnvironmentExp parentEnvironment) {
        this.parentEnvironment = parentEnvironment;
        this.current = new HashMap<>();
    }

    public static class DoubleDefException extends Exception {
        private static final long serialVersionUID = -2733379901827316441L;
    }

    /**
     * Return the definition of the symbol in the environment, or null if the
     * symbol is undefined.
     */
    public ExpDefinition get(Symbol key) {
        ExpDefinition def = current.get(key);
        if (def != null){
            return def;
        }
        if (parentEnvironment != null){
            return parentEnvironment.get(key);
        }
        return null;
    }


    //completons EnvironmentExp pour la table des methodes 
        //nous donne le dictionnaire du pere et du fils
    public HashMap<Symbol, ExpDefinition> AllMembers(){
        HashMap<Symbol, ExpDefinition> fullmembers = new HashMap<>();
        if (parentEnvironment != null){
            fullmembers.putAll( parentEnvironment.AllMembers());
        }
        //on vient ensuite ecraser les redefinitions de method 
        fullmembers.putAll(current);
        return fullmembers;

    }
    //completons EnvironmentExp pour la table des methodes


    /**
     * Add the definition def associated to the symbol name in the environment.
     * 
     * Adding a symbol which is already defined in the environment,
     * - throws DoubleDefException if the symbol is in the "current" dictionary 
     * - or, hides the previous declaration otherwise.
     * 
     * @param name
     *            Name of the symbol to define
     * @param def
     *            Definition of the symbol
     * @throws DoubleDefException
     *             if the symbol is already defined at the "current" dictionary
     *
     */
    public void declare(Symbol name, ExpDefinition def) throws DoubleDefException {
        if (current.containsKey(name)){
            throw new DoubleDefException();
        }
        //associer le symbole a la definition
        current.put(name, def);
    }

}
