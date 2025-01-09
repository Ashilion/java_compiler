package fr.ensimag.deca.tree;

import fr.ensimag.deca.tools.IndentPrintStream;

public class Return extends AbstractReturn{
    private AbstractExpr returnExpr;

    public Return(AbstractExpr returnExpr) {
        this.returnExpr = returnExpr;
    }

    public AbstractExpr getReturnExpr() {
        return this.returnExpr;
    }
    @Override
    public void decompile(IndentPrintStream s) {
        s.print("return ");
        returnExpr.decompile(s);
        s.println(";");
    }
}
