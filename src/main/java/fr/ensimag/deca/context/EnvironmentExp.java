package fr.ensimag.deca.context;

import fr.ensimag.deca.tools.SymbolTable.Symbol;

import java.util.HashMap;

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
 * @author gl52
 * @date 01/01/2025
 */
public class EnvironmentExp {
    /*
     * Ajouté.
     * Utilisé pour calculer l'adresse des variables locales dans la pile (décalage par
     * rapport à la local-base du bloc).
     * Sera MAJ par la méthode `getVarOffset()`
     */
    private int nbVariables = 0;

    private HashMap<Symbol, ExpDefinition> currentEnvironment;
    EnvironmentExp parentEnvironment;
    
    public EnvironmentExp(EnvironmentExp parentEnvironment) {
        this.parentEnvironment = parentEnvironment;
        this.currentEnvironment=new HashMap<>();
    }

    public static class DoubleDefException extends Exception {
        private static final long serialVersionUID = -2733379901827316441L;
    }

    /**
     * Return the definition of the symbol in the environment, or null if the
     * symbol is undefined.
     */
    public ExpDefinition get(Symbol key) {
        ExpDefinition res = currentEnvironment.get(key);
        if (res != null) return res;

        /* Sinon on cherche dans l'environnement parent */
        if (parentEnvironment != null) return parentEnvironment.get(key);

        /* Sinon on a rien trouvé */
        return null;
    }

    public ExpDefinition getCurrentLevel(Symbol key) {
        ExpDefinition res = currentEnvironment.get(key);
        return res;
    }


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
        // Vérifie si le symbole existe déjà dans l'environnement courant
        if (currentEnvironment.containsKey(name)) {
            throw new DoubleDefException();
        }
        // Ajoute le symbole dans l'environnement courant
        currentEnvironment.put(name, def);
    }

    /**
     * Retourne le nombre de variables courant.
     * Incrémente également ce compteur.
     * @return
     */
    public int getVarOffset() {
        return ++nbVariables;
    }

    @Override
    public String toString() {
        return currentEnvironment.toString();
    }
}


