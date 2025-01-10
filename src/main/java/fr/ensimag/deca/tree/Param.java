package fr.ensimag.deca.tree;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class Param extends Tree{


    private AbstractIdentifier type;
    private AbstractIdentifier identifier;

    public AbstractIdentifier getType() {
        return type;
    }

    public Param(AbstractIdentifier type, AbstractIdentifier identifier) {
        this.type = type;
        this.identifier = identifier;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        type.decompile(s);
        s.print(" ");
        identifier.decompile(s);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrintChildren(s,prefix);
        identifier.prettyPrintChildren(s,prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw  new UnsupportedOperationException("Not implemented yet");
    }
}
