package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.DivisionByZeroError;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.REM;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;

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

        compiler.addInstruction(new REM(new RegisterOffset(0, GPRegister.SP), GPRegister.R1));
        compiler.addInstruction(new BOV(DivisionByZeroError.getInstance().getLabel(compiler)));
        compiler.addInstruction(new SUBSP(1));
    }


    @Override
    protected String getOperatorName() {
        return "%";
    }

}
