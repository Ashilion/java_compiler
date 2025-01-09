package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.instructions.SGT;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Greater extends AbstractOpIneq {

    public Greater(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return ">";
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        super.codeGenInst(compiler);

        compiler.addInstruction(new SGT(compiler.getRegisterManager().peekRegister()));
    }

    @Override
    public BiFunction<Number, Number, KnownValue<Boolean>> getOperationCmp(){
        return (a, b) -> new KnownValue<Boolean>(a.doubleValue() > b.doubleValue());
    }

}
