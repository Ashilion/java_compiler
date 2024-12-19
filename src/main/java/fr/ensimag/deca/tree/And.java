package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;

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
        Location pos = this.getLocation();
        Label returnFalse = new Label("RETURN_FALSE"+pos.toStringEscape());
        Label firstFalse = new Label("FIRST_FALSE"+pos.toStringEscape());
        Label finAND = new Label("FIN_AND"+pos.toStringEscape());
        BooleanLiteral trueLiteral = new BooleanLiteral(true);
        BooleanLiteral falseLiteral = new BooleanLiteral(false);

        this.getLeftOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, GPRegister.R1));
        compiler.addInstruction(new BEQ(returnFalse)); // si le premier dans le et est faux ontermine

        // on teste le 2e opérande
        this.getRightOperand().codeGenInst(compiler);
        compiler.addInstruction(new CMP(0, GPRegister.R1));
        compiler.addInstruction(new BEQ(returnFalse)); // si le deuxieme est faux on ret faux

        trueLiteral.codeGenInst(compiler);
        compiler.addInstruction(new BRA(finAND));

        compiler.addLabel(returnFalse);
        falseLiteral.codeGenInst(compiler);

        compiler.addLabel(finAND);
    }


}
