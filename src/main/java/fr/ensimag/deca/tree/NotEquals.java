package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.SNE;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class NotEquals extends AbstractOpExactCmp {

    public NotEquals(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "!=";
    }


    protected void codeGenInst(DecacCompiler compiler) {
        super.codeGenInst(compiler);

        compiler.addInstruction(new SNE(compiler.getRegisterManager().peekRegister()));
    }
}
