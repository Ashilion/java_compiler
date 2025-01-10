package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.DAddr;

import java.io.PrintStream;

public class DotOperationField extends AbstractDotOperation {
    private AbstractExpr object;
    private AbstractIdentifier field;

    public DotOperationField(AbstractExpr object, AbstractIdentifier field) {
        this.object = object;
        this.field = field;
    }


    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        throw new UnsupportedOperationException("Not supported yet.");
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
    public DAddr getAdress() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ClassDefinition getClassDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Definition getDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public FieldDefinition getFieldDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public MethodDefinition getMethodDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public SymbolTable.Symbol getName() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ExpDefinition getExpDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public VariableDefinition getVariableDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setDefinition(Definition definition) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Type verifyType(DecacCompiler compiler) throws ContextualError {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
