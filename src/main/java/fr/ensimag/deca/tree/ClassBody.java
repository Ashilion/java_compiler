package fr.ensimag.deca.tree;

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

    @Override
    protected void iterChildren(TreeFunction f) {
        fields.iterChildren(f);
        methods.iterChildren(f);
    }
}
