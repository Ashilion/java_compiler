package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class ListDeclField extends TreeList<AbstractDeclField> {

    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclField i : getList()) {
            i.decompile(s);
            s.println();
        }
    }

    public void verify(DecacCompiler compiler, EnvironmentExp env, ClassDefinition c) throws ContextualError {
        for (int i = 0; i < getList().size(); i++) {
            getList().get(i).verifyDeclField(compiler,env,c, i);
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
            for (AbstractDeclField i : getList()) {
                i.prettyPrintChildren(s, prefix);
            }
    }

}
