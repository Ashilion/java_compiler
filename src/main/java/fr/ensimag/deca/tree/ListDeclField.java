package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.FieldDefinition;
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

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
            for (AbstractDeclField i : getList()) {
                i.prettyPrintChildren(s, prefix);
            }
    }

}
