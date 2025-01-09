package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.DivisionByZeroError;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.REM;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Modulo extends AbstractOpArith {

    public Modulo(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /* Override ici car modulo n'est pertinent que sur des entiers */
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        if (!(leftType.sameType(rightType) && leftType.isInt())) {
            throw new ContextualError(
                    "opérateur modulo appliqué sur un float",
                    getLocation()
            );
        }
        setType(compiler.environmentType.INT);

        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        // partie de droite le plus récent - libéré
        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        // partie de gauche ou le resultat sera stocké - reste utilisé
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        compiler.addInstruction(new REM(rightReg, leftReg));
        compiler.getErrorManager().addBOV(DivisionByZeroError.getInstance(), compiler);
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    public BiFunction<Integer, Integer, KnownValue<Integer>> getOperationInt() {
        return (a, b) -> new KnownValue<Integer>(a % b);
    }

    @Override
    public BiFunction<Float, Float, KnownValue<Float>> getOperationFloat() {
        throw new DecacInternalError(
                "[constant-folding] Impossible de faire un modulo entre deux floats"
        );
    }


    @Override
    protected String getOperatorName() {
        return "%";
    }

}
