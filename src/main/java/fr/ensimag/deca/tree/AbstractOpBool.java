package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractOpBool extends AbstractBinaryExpr {

    public AbstractOpBool(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        /* On vérifie que les expressions sont des nombres */
        if (!leftType.isBoolean()) {
            throw new ContextualError(
                    "L'expression " + getLeftOperand().decompile() + " n'est pas un boolean",
                    getLeftOperand().getLocation()
            );
        }

        if (!rightType.isBoolean()) {
            throw new ContextualError(
                    "L'expression " + getRightOperand().decompile() + " n'est pas un boolean",
                    getRightOperand().getLocation()
            );
        }

        setType(compiler.environmentType.BOOLEAN);
        return compiler.environmentType.BOOLEAN;
    }

    public abstract BiFunction<Boolean, Boolean, KnownValue<Boolean>> getOperationBool();

    /*
     * On peut suppress les warning car on utilse isKnownValue() avant de cast.
     * Donc on est sûr qu'ils sont des KnownValue.
     */
    @SuppressWarnings("unchecked")
    @Override
    public KnownValue<?> applyOp(AbstractExpr leftVal, AbstractExpr rightVal) {
        KnownValue<Boolean> left = (KnownValue<Boolean>) leftVal;
        KnownValue<Boolean> right = (KnownValue<Boolean>) rightVal;

        return getOperationBool().apply(left.getValue(), right.getValue());
    }
}
