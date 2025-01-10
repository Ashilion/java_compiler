package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.util.ListIterator;

/**
 * 
 * @author gl52
 * @date 01/01/2025
 */
public class ListInst extends TreeList<AbstractInst> {

    /**
     * Implements non-terminal "list_inst" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     * @param localEnv corresponds to "env_exp" attribute
     * @param currentClass 
     *          corresponds to "class" attribute (null in the main bloc).
     * @param returnType
     *          corresponds to "return" attribute (void in the main bloc).
     */    
    public void verifyListInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        for (AbstractInst i : getList()) {
            i.verifyInst(compiler, localEnv, currentClass, returnType);
        }
    }

    public void codeGenListInst(DecacCompiler compiler) {
        for (AbstractInst i : getList()) {
            i.codeGenInst(compiler);
        }
    }

    public void optimizeBasic(DecacCompiler compiler) {
        for (AbstractInst i : getList()) {
            i.optimizeBasic(compiler);
        }
    }

    @Override
    public ListInst deadCodeRemoval(DecacCompiler compiler) {
        ListIterator<AbstractInst> it = listIterator();
        while (it.hasNext()) {
            AbstractInst c = it.next();
            ListInst newInst = c.deadCodeRemoval(compiler);
            if (newInst != null) {
                /* On remplace l'instruction courante */
                it.remove();
                for (AbstractInst i : newInst.getList()) {
                    it.add(i);
                }
            }
        }

        /* Valeur ignorée */
        return null;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        int idx = 0;
        int size = getList().size();
        for (AbstractInst i : getList()) {
            if (idx++ == size - 1) s.setLastLine(true);
            i.decompileInst(s);
            s.println();
        }
    }
}
