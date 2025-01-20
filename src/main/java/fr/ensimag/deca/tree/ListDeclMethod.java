package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class ListDeclMethod extends TreeList<AbstractDeclMethod> {

    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclMethod i : getList()) {
            i.decompile(s);
        }
    }

    public void verifyMembers(DecacCompiler compiler, ClassDefinition currentClass ) throws ContextualError {
        for(AbstractDeclMethod i : getList()) {
            i.verifyDeclMethodMembers(compiler, currentClass);
        }
    }

    public void verifyBody(DecacCompiler compiler, ClassDefinition currentClass ) throws ContextualError {
        for(AbstractDeclMethod i : getList()) {
            i.verifyDeclMethodBody(compiler, currentClass);
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        for (AbstractDeclMethod i : getList()) {
            i.prettyPrintChildren(s, prefix);
        }
    }

     public void codeGenMethods(DecacCompiler compiler){
        for (AbstractDeclMethod i : getList()) {
            i.codeGenDeclMethod(compiler);
        }
    }
}
