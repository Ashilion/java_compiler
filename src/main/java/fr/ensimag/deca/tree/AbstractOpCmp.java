package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.CMP;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractOpCmp extends AbstractBinaryExpr {

    public AbstractOpCmp(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {

        super.verifyExpr(compiler, localEnv, currentClass);
        setType(compiler.environmentType.BOOLEAN);
        return getType();

    }

    //TODO factoriser : même chose que codeGen de opArith
    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /*
         * Le patron est toujours le même pour les opérateurs
         * arithmétiques:
         *  1 - On génère le résultat de l'opérande droit
         *  2 - On génère le résultat de l'opérande gauche
         *  3 - On applique l'opération (donc dans la sous-classe fille)
         */
        getLeftOperand().codeGenInst(compiler);
        getRightOperand().codeGenInst(compiler);

        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        compiler.addInstruction(new CMP(rightReg, leftReg));
        compiler.getRegisterManager().switchPoppedRegisters();

        // Chaque classe fille implémentera sa partie spécifique

    }

    public abstract BiFunction<Number, Number, KnownValue<Boolean>> getOperationCmp();

    /*
     * On peut suppress les warning car on utilse isKnownValue() avant de cast.
     * Donc on est sûr qu'ils sont des KnownValue.
     */
    @SuppressWarnings("unchecked")
    @Override
    public KnownValue<?> applyOp(AbstractExpr leftVal, AbstractExpr rightVal) {
        KnownValue<Number> left = (KnownValue<Number>) leftVal;
        KnownValue<Number> right = (KnownValue<Number>) rightVal;

        return getOperationCmp().apply(left.getValue(), right.getValue());
    }

}
