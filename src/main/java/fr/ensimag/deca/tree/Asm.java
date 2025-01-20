package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.InlinePortion;

import java.io.PrintStream;

public class Asm extends AbstractInst {
    String asmCode;
    public Asm(String asmCode) {
        this.asmCode = asmCode.substring(1, asmCode.length() - 1).replace("\\", "");
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError {
        /* Rien à faire */
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        compiler.add(new InlinePortion(this.asmCode));
    }

    @Override
    public void decompile(IndentPrintStream s) {
        String decompiledAsm = asmCode.replace("\"", "\\\"");
        s.print("asm(\"" + decompiledAsm + "\");");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {

    }

    @Override
    protected void iterChildren(TreeFunction f) {

    }
}
