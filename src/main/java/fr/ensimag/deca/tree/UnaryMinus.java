package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.OPP;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class UnaryMinus extends AbstractUnaryExpr {

    public UnaryMinus(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type operandType = getOperand().verifyExpr(compiler, localEnv, currentClass);

        if (!(operandType.isFloat() || operandType.isInt())) {
            throw new ContextualError(
                    "Unary minus can only be applied to a numeric type (int or float)",
                    getLocation()
            );
        }
        setType(operandType);

        return operandType;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        getOperand().codeGenInst(compiler);

        GPRegister reg = compiler.getRegisterManager().peekRegister();
        compiler.addInstruction(new OPP(reg, reg));
    }

    /*
     * On peut suppress les warning car on utilse isKnownValue() dans le
     * tryConstantFolding pour être certain que val est un KnownValue.
     */

    @Override
    public KnownValue<?> applyOp(AbstractExpr val) {
        KnownValue<?> value = (KnownValue<?>) val;

        if (value.isInt()) return new KnownValue<>(-(Integer) value.getValue());
        else if (value.isFloat()) return new KnownValue<>(-(Float) value.getValue());
        else {
            throw new DecacInternalError(
                    "[constant-folding] Impossible d'appliquer un moins unaire sur "
                    + value.getValue().getClass()
            );
        }
    }




    @Override
    protected String getOperatorName() {
        return "-";
    }

}
