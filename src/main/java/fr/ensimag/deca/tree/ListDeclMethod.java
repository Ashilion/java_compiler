package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class ListDeclMethod extends TreeList<AbstractDeclMethod> {

    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclMethod i : getList()) {
            i.decompile(s);
        }
    }

//    @Override
    public void verify(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass ) throws ContextualError {
        for(AbstractDeclMethod i : getList()) {
            i.verifyDeclMethod(compiler, localEnv, currentClass);
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        for (AbstractDeclMethod i : getList()) {
            i.prettyPrintChildren(s, prefix);
        }
    }
}
