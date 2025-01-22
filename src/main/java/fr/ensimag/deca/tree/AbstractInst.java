package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

/**
 * Instruction
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractInst extends Tree {
    
    /**
     * Implements non-terminal "inst" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains the "env_types" attribute
     * @param localEnv corresponds to the "env_exp" attribute
     * @param currentClass 
     *          corresponds to the "class" attribute (null in the main bloc).
     * @param returnType
     *          corresponds to the "return" attribute (void in the main bloc).
     */    
    protected abstract void verifyInst(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError;

    /**
     * Generate assembly code for the instruction.
     * 
     * @param compiler
     */
    protected abstract void codeGenInst(DecacCompiler compiler);

    public void optimizeBasic(DecacCompiler compiler) {
        /* Les classes filles possédant des optimisations feront un Override. */
    }

    @Override
    public ListInst deadCodeRemoval(DecacCompiler compiler) {
        /* Sera override par les classes filles qui en ont besoin */
        return null;
    }


    /**
     * Utilisé pour déterminer si une instruction est une expression ou pas.
     * Par exemple:
     * if (...) {...} n'est pas une expression mais
     * 2 + 3; l'est.
     *
     * @return true si l'instruction est aussi une expression, false sinon
     */
    public boolean isExpression() {
        return false;
    }

    /**
     * Decompile the tree, considering it as an instruction.
     *
     * In most case, this simply calls decompile(), but it may add a semicolon if needed
     */
    protected void decompileInst(IndentPrintStream s) {
        decompile(s);
    }
}
