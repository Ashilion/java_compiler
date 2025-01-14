package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.labels.LabelManager;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class And extends AbstractOpBool {

    public And(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected String getOperatorName() {
        return "&&";
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère le code pour les opérandes droites et gauches */
        LabelManager lblMngr = compiler.getLabelManager();

        Label returnFalse = lblMngr.getOpBoolLabels().getFalseLabel();
        Label finAND = lblMngr.getOpBoolLabels().getEndLabel();

        this.getLeftOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(returnFalse)); // si le premier dans le et est faux ontermine
        compiler.getRegisterManager().switchPoppedRegisters();

        // on teste le 2e opérande
        this.getRightOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, compiler.getRegisterManager().popRegister()));
        compiler.addInstruction(new BEQ(returnFalse)); // si le deuxieme est faux on ret faux
        compiler.getRegisterManager().switchPoppedRegisters();

        compiler.addInstruction(new LOAD(1, compiler.getRegisterManager().peekRegister()));
        compiler.addInstruction(new BRA(finAND));

        compiler.addLabel(returnFalse);
        compiler.addInstruction(new LOAD(0, compiler.getRegisterManager().peekRegister()));

        compiler.addLabel(finAND);
    }


}
