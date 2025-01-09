package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class KnownValue<T> extends AbstractExpr {
    private T value;
    public KnownValue(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    public boolean isInt() {
        /* Pas le choix d'utiliser instanceof */
        return value instanceof Integer;
    }

    public boolean isFloat() {
        return value instanceof Float;
    }

    public boolean isBoolean() {
        return value instanceof Boolean;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* ToDo: rendre + propre */
        if (isBoolean()) {
            new BooleanLiteral((Boolean) value).codeGenInst(compiler);
        } else if (isFloat()) {
            new FloatLiteral((Float) value).codeGenInst(compiler);
        } else if (isInt()) {
            new IntLiteral((Integer) value).codeGenInst(compiler);
        }
    }


    @Override
    public boolean isKnownValue() {
        return true;
    }


    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        return null;
    }


    @Override
    public void decompile(IndentPrintStream s) {

    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {

    }

    @Override
    protected void iterChildren(TreeFunction f) {

    }
}
