package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class ClassBody extends Tree{
    private final ListDeclField fields;
    private final ListDeclMethod methods;

    private EnvironmentExp classEnv;

    public ClassBody(ListDeclField fields, ListDeclMethod methods) {
        this.fields = fields;
        this.methods = methods;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        fields.decompile(s);
        methods.decompile(s);
        s.println();
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        fields.prettyPrintChildren(s, prefix);
        methods.prettyPrintChildren(s, prefix);
    }

    protected void verifyMembers(DecacCompiler compiler, ClassDefinition c) throws ContextualError {
        classEnv = new EnvironmentExp(null);
        fields.verify(compiler, classEnv, c);
        methods.verifyMembers(compiler, classEnv,c);
    }


    protected void verifyBody(DecacCompiler compiler, ClassDefinition c) throws ContextualError {
        fields.verify(compiler, classEnv, c);
        methods.verifyBody(compiler, classEnv, c);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        fields.iterChildren(f);
        methods.iterChildren(f);
    }
}
