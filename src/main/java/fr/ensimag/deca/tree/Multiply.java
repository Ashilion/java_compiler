package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.OverflowError;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.MUL;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class Multiply extends AbstractOpArith {
    public Multiply(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        compiler.addInstruction(new MUL(new RegisterOffset(0, GPRegister.SP), GPRegister.R1));
        if(getType().isFloat()){
            compiler.addInstruction(new BOV(OverflowError.getInstance().getLabel(compiler)));
        }
        compiler.addInstruction(new SUBSP(1));
    }

    @Override
    protected String getOperatorName() {
        return "*";
    }

}
