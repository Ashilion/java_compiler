package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public abstract class AbstractReturn extends AbstractInst{


    @Override
    protected abstract void codeGenInst(DecacCompiler compiler);

    @Override
    public abstract void decompile(IndentPrintStream s);

    @Override
    protected abstract void prettyPrintChildren(PrintStream s, String prefix);

    @Override
    protected abstract void iterChildren(TreeFunction f);
}
