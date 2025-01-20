package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

/**
 * List of expressions (eg list of parameters).
 *
 * @author gl52
 * @date 01/01/2025
 */
public class ListExpr extends TreeList<AbstractExpr> {


    @Override
    public void decompile(IndentPrintStream s) {
        int i = 0;
        int size = getList().size();
        for (AbstractExpr expr : getList()){
            expr.decompile(s);
            if (i++ < size -1 ) s.print(", ");
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        for (AbstractExpr expr : getList()){
            expr.prettyPrintChildren(s,prefix);
        }
    }
}
