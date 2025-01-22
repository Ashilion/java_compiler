package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;

public class This extends AbstractLValue {
    DeclClass currentClass;

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("this");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        if(currentClass == null) {
            throw new ContextualError("Can't use this outside a class", getLocation());
        }
        Type type = currentClass.getType();
        setType(type);
        return type;
    }

    @Override
    public void gencodeAdress(DecacCompiler compiler) {
        DAddr selfAdr = getAdress();
        compiler.addInstruction(new LOAD(selfAdr, compiler.getRegisterManager().getAvailableRegister()));
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        GPRegister register = compiler.getRegisterManager().getAvailableRegister();
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), register));
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }

    @Override
    public DAddr getAdress() {
        return new RegisterOffset(-2, Register.LB);
    }

    @Override
    boolean isAffectable() {
        return true;
    }


}
