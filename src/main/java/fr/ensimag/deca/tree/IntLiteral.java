package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;

/**
 * Integer literal
 *
 * @author gl52
 * @date 01/01/2025
 */
public class IntLiteral extends AbstractExpr {
    public int getValue() {
        return value;
    }

    private int value;

    public IntLiteral(int value) {
        this.value = value;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /* Rien à vérifier ici */
        setType(compiler.environmentType.INT);
        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        GPRegister reg = compiler.getRegisterManager().getAvailableRegister();
        compiler.addInstruction(new LOAD(new ImmediateInteger(value), reg));
    }

    @Override
    public boolean equals(Object obj) {
        System.out.println("equals int litteral");
        if (obj instanceof IntLiteral) {
            IntLiteral o = (IntLiteral) obj;
            return o.value == this.value;
        }
        return false;
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return new KnownValue<Integer>(value);
    }


    @Override
    String prettyPrintNode() {
        return "Int (" + getValue() + ")";
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print(Integer.toString(value));
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

}
