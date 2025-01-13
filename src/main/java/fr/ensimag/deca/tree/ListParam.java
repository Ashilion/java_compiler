package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class ListParam extends TreeList<Param> {

    public void verifyListParamMembers(DecacCompiler compiler) throws ContextualError {
        for (Param p : getList()){
            p.verifyParamMember(compiler);
        }
    }

    public EnvironmentExp verifyParameters(DecacCompiler compiler) throws ContextualError {
        EnvironmentExp res = new EnvironmentExp(null);
        for (Param p : getList()){
            p.verifyParam(compiler, res);
        }
        return res;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        int i = 0;
        int size = getList().size();
        for (Param p : getList()){
            p.decompile(s);
            if (i++ < size -1 ) s.print(", ");
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        for (Param p : getList()) {
            p.prettyPrintChildren(s,prefix);
        }
    }
}
