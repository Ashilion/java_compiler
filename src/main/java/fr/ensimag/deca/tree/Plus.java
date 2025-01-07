package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.OverflowError;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.ADD;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;

import javax.sound.midi.SysexMessage;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class Plus extends AbstractOpArith {
    public Plus(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        compiler.addInstruction(new ADD(rightReg, leftReg));
        if(getType().isFloat()) {
            compiler.addInstruction(new BOV(OverflowError.getInstance().getLabel(compiler)));
        }
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    protected String getOperatorName() {
        return "+";
    }
}
