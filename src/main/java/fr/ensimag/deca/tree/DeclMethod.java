package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class DeclMethod extends AbstractDeclMethod{
    final private AbstractIdentifier returnType;
    final private AbstractIdentifier methodName;
    final private ListParam listParam;

    private ListDeclVar declVariables;
    private ListInst insts;

    public DeclMethod(AbstractIdentifier returnType, AbstractIdentifier methodName,ListParam listParam, ListDeclVar declVariables, ListInst insts) {
        this.returnType = returnType;
        this.methodName = methodName;
        this.listParam = listParam;
        this.declVariables = declVariables;
        this.insts = insts;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void verifyDeclMethod(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void codeGenDeclMethod(DecacCompiler compiler) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
