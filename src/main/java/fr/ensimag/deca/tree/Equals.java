package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.instructions.SEQ;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Equals extends AbstractOpExactCmp {

    public Equals(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "==";
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        super.codeGenInst(compiler);

        compiler.addInstruction(new SEQ(compiler.getRegisterManager().peekRegister()));
    }

    @Override
    public BiFunction<Number, Number, KnownValue<Boolean>> getOperationCmp(){
        return (a, b) -> new KnownValue<Boolean>(a.equals(b));
    }
}
