package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.SEQ;
import fr.ensimag.ima.pseudocode.instructions.SNE;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Not extends AbstractUnaryExpr {

    public Not(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type operandType = getOperand().verifyExpr(compiler, localEnv, currentClass);
        if (!operandType.isBoolean()) {
            throw new ContextualError(
                    "L'expression " + getOperand().decompile() + " n'est pas un boolean",
                    getOperand().getLocation()
            );
        }
        setType(operandType);

        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        getOperand().codeGenInst(compiler);

        GPRegister reg = compiler.getRegisterManager().peekRegister();
        compiler.addInstruction(new CMP(1, reg));
        compiler.addInstruction(new SNE(reg));
    }

    /*
     * On peut suppress les warning car on utilse isKnownValue() dans le
     * tryConstantFolding pour être certain que val est un KnownValue.
     */
    @SuppressWarnings("unchecked")
    @Override
    public KnownValue<?> applyOp(AbstractExpr val) {
        KnownValue<Boolean> value = (KnownValue<Boolean>) val;

        return new KnownValue<Boolean>(!value.getValue());
    }


    @Override
    protected String getOperatorName() {
        return "!";
    }
}
