package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.instructions.RTS;

import java.io.PrintStream;

public class ListDeclField extends TreeList<AbstractDeclField> {

    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclField i : getList()) {
            i.decompile(s);
            s.println();
        }
    }

    public void verifyMembers(DecacCompiler compiler, ClassDefinition c) throws ContextualError {
        for (AbstractDeclField i : getList()) {
            i.verifyDeclFieldMembers(compiler,c);
        }
    }

    public void verifyBody(DecacCompiler compiler, ClassDefinition c) throws ContextualError {
        for (AbstractDeclField i : getList()) {
            i.verifyDeclFieldBody(compiler,c);
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
            for (AbstractDeclField i : getList()) {
                i.prettyPrintChildren(s, prefix);
            }
    }

    protected void codeGenInit(DecacCompiler compiler) {
        for (AbstractDeclField i : getList()) {
            i.codeGenInit(compiler);
        }
        compiler.getRegisterManager().contextSwitchEnd();
        compiler.addInstruction(new RTS()); // retourne là où il était avant
    }

}
