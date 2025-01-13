package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

import java.io.PrintStream;

public abstract class AbstractDeclField extends Tree{
    /**
     * Implements non-terminal "decl_field"
     * @param compiler contains "env_types" attribute
     * @param localEnv
     *   its "parentEnvironment" corresponds to the "env_exp_sup" attribute
     *   in precondition, its "current" dictionary corresponds to
     *      the "env_exp" attribute
     *   in postcondition, its "current" dictionary corresponds to
     *      the synthetized attribute
     * @param currentClass
     *          corresponds to the "class" attribute (null in the main bloc).
     */

    protected abstract void verifyDeclFieldMembers(DecacCompiler compiler, ClassDefinition currentClass)
            throws ContextualError;

    protected abstract void verifyDeclFieldBody(DecacCompiler compiler, ClassDefinition currentClass)
            throws ContextualError;

    public abstract void codeGenDeclField(DecacCompiler compiler);

}
