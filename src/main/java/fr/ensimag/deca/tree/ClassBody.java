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

    /**
     * PASSE 2
     */
    protected void verifyClassMembers(DecacCompiler compiler, ClassDefinition c) throws ContextualError {
        fields.verifyMembers(compiler, c);
        methods.verifyMembers(compiler,c);
    }

    /**
     * PASSE 3
     */
    protected void verifyClassBody(DecacCompiler compiler, ClassDefinition c) throws ContextualError {
        fields.verifyBody(compiler, c);
        methods.verifyBody(compiler, c);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        fields.iterChildren(f);
        methods.iterChildren(f);
    }

    protected void codeGenInit(DecacCompiler compiler){
        fields.codeGenInit(compiler);
    }

    protected void codeGenMethods(DecacCompiler compiler){
        methods.codeGenMethods(compiler);
    }
}
