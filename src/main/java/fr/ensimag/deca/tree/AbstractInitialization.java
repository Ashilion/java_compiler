package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 * Initialization (of variable, field, ...)
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractInitialization extends Tree {
    
    /**
     * Implements non-terminal "initialization" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     * @param t corresponds to the "type" attribute
     * @param localEnv corresponds to the "env_exp" attribute
     * @param currentClass 
     *          corresponds to the "class" attribute (null in the main bloc).
     */
    protected abstract void verifyInitialization(DecacCompiler compiler,
            Type t, EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError;

    /**
     * Génère le code permettant correspondant à l'expression utilisée pour initialiser une variable.
     * Comme on peut ne pas avoir d'initialisation, cette méthode renvoie true si du code a été généré.
     * @param compiler
     * @return
     */
    public abstract boolean codeGenInitialization(DecacCompiler compiler);

    public abstract void optimizeBasic(DecacCompiler compiler);

    /**
     * Pour savoir si il y a ou non une initialisation
     * @return true si l'initialisation existe, faux sinon
     */
    public boolean exists() {
        return false;
    }

}
